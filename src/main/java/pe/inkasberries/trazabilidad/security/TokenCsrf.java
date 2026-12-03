package pe.inkasberries.trazabilidad.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Tokens anti-CSRF (Cross-Site Request Forgery): cada formulario POST lleva
 * un token aleatorio ligado a la sesión que un sitio externo no puede conocer.
 */
public final class TokenCsrf {

    public static final String ATRIBUTO_SESION = "csrfToken";
    public static final String PARAMETRO = "_csrf";

    private static final SecureRandom RANDOM = new SecureRandom();

    private TokenCsrf() {
    }

    public static String generar() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /** Comparación en tiempo constante (evita ataques de temporización). */
    public static boolean coincide(String esperado, String recibido) {
        if (esperado == null || recibido == null) {
            return false;
        }
        return MessageDigest.isEqual(esperado.getBytes(StandardCharsets.UTF_8),
                recibido.getBytes(StandardCharsets.UTF_8));
    }
}
