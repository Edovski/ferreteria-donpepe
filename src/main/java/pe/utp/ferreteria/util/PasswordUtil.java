package pe.utp.ferreteria.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Calcula el hash SHA-256 de una contraseña en hexadecimal minúscula (64 caracteres),
 * igual que SHA2('clave', 256) de MySQL. Así coincide con los usuarios del script de la BD.
 */
public final class PasswordUtil {

    private PasswordUtil() {
    }

    public static String sha256(String texto) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(texto.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            // Todas las JVM traen SHA-256: si falta, es un error grave de instalación.
            throw new IllegalStateException("SHA-256 no está disponible en esta JVM.", e);
        }
    }
}
