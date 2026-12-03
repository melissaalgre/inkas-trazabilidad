package pe.inkasberries.trazabilidad.security;

import com.google.common.base.Preconditions;
import org.mindrot.jbcrypt.BCrypt;

/**
 * Hash de contraseñas con BCrypt: incluye sal aleatoria y factor de costo
 * configurable, lo que dificulta ataques de diccionario y fuerza bruta.
 */
public class BCryptPasswordHasher implements PasswordHasher {

    private final int costo;

    public BCryptPasswordHasher() {
        this(10);
    }

    /** @param costo factor de trabajo (4–31). 10 es un buen equilibrio para el entorno académico. */
    public BCryptPasswordHasher(int costo) {
        Preconditions.checkArgument(costo >= 4 && costo <= 31, "El costo de BCrypt debe estar entre 4 y 31");
        this.costo = costo;
    }

    @Override
    public String hash(String passwordPlano) {
        Preconditions.checkArgument(passwordPlano != null && !passwordPlano.isEmpty(),
                "La contraseña no puede estar vacía");
        return BCrypt.hashpw(passwordPlano, BCrypt.gensalt(costo));
    }

    @Override
    public boolean verificar(String passwordPlano, String hash) {
        if (passwordPlano == null || hash == null || !hash.startsWith("$2")) {
            return false;
        }
        try {
            return BCrypt.checkpw(passwordPlano, hash);
        } catch (IllegalArgumentException e) {
            return false; // hash con formato inválido
        }
    }
}
