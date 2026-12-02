package co.edu.liceo.biblioteca.util;

import java.nio.ByteBuffer;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Cifra y verifica contraseñas con PBKDF2 (salt aleatorio + 100.000 iteraciones).
 *
 * <p>Usa el mismo formato que {@code PasswordHasher} de ASP.NET Core Identity (versión 3),
 * así los usuarios ya registrados en la base de datos pueden iniciar sesión en esta versión
 * Java sin volver a crear sus contraseñas:</p>
 * <pre>
 * [0x01][PRF: 4 bytes][iteraciones: 4 bytes][largo del salt: 4 bytes][salt][subclave]
 * </pre>
 *
 * @author Laura Daniela Roballo Herrera
 */
public final class CifradorContrasenia {

    private static final byte MARCA_VERSION_3 = 0x01;
    private static final byte MARCA_VERSION_2 = 0x00;
    private static final int PRF_HMAC_SHA1 = 0;
    private static final int PRF_HMAC_SHA256 = 1;
    private static final int PRF_HMAC_SHA512 = 2;
    private static final int ITERACIONES = 100_000;
    private static final int BYTES_SALT = 16;
    private static final int BYTES_SUBCLAVE = 32;
    private static final int LARGO_ENCABEZADO = 13;

    private static final SecureRandom GENERADOR_ALEATORIO = new SecureRandom();

    private CifradorContrasenia() {
    }

    /**
     * Cifra una contraseña en texto plano.
     *
     * @param contrasenia contraseña escrita por el usuario
     * @return texto en Base64 que se guarda en la columna {@code Usuario.Contrasenia}
     */
    public static String cifrar(String contrasenia) {
        byte[] salt = new byte[BYTES_SALT];
        GENERADOR_ALEATORIO.nextBytes(salt);
        byte[] subclave = derivarClave(contrasenia, salt, PRF_HMAC_SHA512, ITERACIONES, BYTES_SUBCLAVE);

        ByteBuffer contenido = ByteBuffer.allocate(LARGO_ENCABEZADO + BYTES_SALT + BYTES_SUBCLAVE);
        contenido.put(MARCA_VERSION_3);
        contenido.putInt(PRF_HMAC_SHA512);
        contenido.putInt(ITERACIONES);
        contenido.putInt(BYTES_SALT);
        contenido.put(salt);
        contenido.put(subclave);
        return Base64.getEncoder().encodeToString(contenido.array());
    }

    /**
     * Comprueba si la contraseña ingresada corresponde al valor cifrado guardado.
     *
     * @param contraseniaIngresada contraseña escrita en el formulario de inicio de sesión
     * @param contraseniaCifrada   valor leído de la base de datos
     * @return {@code true} si coinciden
     */
    public static boolean verificar(String contraseniaIngresada, String contraseniaCifrada) {
        if (contraseniaIngresada == null || contraseniaCifrada == null || contraseniaCifrada.isBlank()) {
            return false;
        }

        byte[] contenido;
        try {
            contenido = Base64.getDecoder().decode(contraseniaCifrada);
        } catch (IllegalArgumentException error) {
            return false;   // no es un valor cifrado válido
        }

        if (contenido.length > 0 && contenido[0] == MARCA_VERSION_3) {
            return verificarVersion3(contraseniaIngresada, contenido);
        }
        if (contenido.length == 1 + BYTES_SALT + BYTES_SUBCLAVE && contenido[0] == MARCA_VERSION_2) {
            return verificarVersion2(contraseniaIngresada, contenido);
        }
        return false;
    }

    private static boolean verificarVersion3(String contraseniaIngresada, byte[] contenido) {
        if (contenido.length < LARGO_ENCABEZADO) {
            return false;
        }
        ByteBuffer lector = ByteBuffer.wrap(contenido, 1, contenido.length - 1);
        int prf = lector.getInt();
        int iteraciones = lector.getInt();
        int largoSalt = lector.getInt();
        int largoSubclave = contenido.length - LARGO_ENCABEZADO - largoSalt;
        if (largoSalt < 16 || largoSubclave < 16 || iteraciones <= 0) {
            return false;
        }

        byte[] salt = new byte[largoSalt];
        byte[] subclaveGuardada = new byte[largoSubclave];
        lector.get(salt);
        lector.get(subclaveGuardada);

        byte[] subclaveCalculada = derivarClave(contraseniaIngresada, salt, prf, iteraciones, largoSubclave);
        return MessageDigest.isEqual(subclaveGuardada, subclaveCalculada);   // comparación en tiempo constante
    }

    private static boolean verificarVersion2(String contraseniaIngresada, byte[] contenido) {
        byte[] salt = new byte[BYTES_SALT];
        byte[] subclaveGuardada = new byte[BYTES_SUBCLAVE];
        System.arraycopy(contenido, 1, salt, 0, BYTES_SALT);
        System.arraycopy(contenido, 1 + BYTES_SALT, subclaveGuardada, 0, BYTES_SUBCLAVE);

        byte[] subclaveCalculada = derivarClave(contraseniaIngresada, salt, PRF_HMAC_SHA1, 1000, BYTES_SUBCLAVE);
        return MessageDigest.isEqual(subclaveGuardada, subclaveCalculada);
    }

    private static byte[] derivarClave(String contrasenia, byte[] salt, int prf, int iteraciones, int largoBytes) {
        String algoritmo;
        switch (prf) {
            case PRF_HMAC_SHA1:
                algoritmo = "PBKDF2WithHmacSHA1";
                break;
            case PRF_HMAC_SHA256:
                algoritmo = "PBKDF2WithHmacSHA256";
                break;
            case PRF_HMAC_SHA512:
                algoritmo = "PBKDF2WithHmacSHA512";
                break;
            default:
                throw new IllegalArgumentException("Algoritmo de cifrado no soportado: " + prf);
        }

        PBEKeySpec especificacion = new PBEKeySpec(contrasenia.toCharArray(), salt, iteraciones, largoBytes * 8);
        try {
            return SecretKeyFactory.getInstance(algoritmo).generateSecret(especificacion).getEncoded();
        } catch (GeneralSecurityException error) {
            throw new IllegalStateException("No fue posible cifrar la contraseña.", error);
        } finally {
            especificacion.clearPassword();
        }
    }
}
