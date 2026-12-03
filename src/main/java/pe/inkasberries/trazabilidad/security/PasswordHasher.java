package pe.inkasberries.trazabilidad.security;

/** Abstracción del algoritmo de hash de contraseñas (RNF-02). */
public interface PasswordHasher {

    /** @return hash irreversible y con sal de la contraseña */
    String hash(String passwordPlano);

    /** @return {@code true} si la contraseña corresponde al hash */
    boolean verificar(String passwordPlano, String hash);
}
