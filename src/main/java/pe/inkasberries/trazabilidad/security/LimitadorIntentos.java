package pe.inkasberries.trazabilidad.security;

/** Controla intentos fallidos de inicio de sesión para mitigar fuerza bruta. */
public interface LimitadorIntentos {

    boolean estaBloqueado(String clave);

    void registrarFallo(String clave);

    void reiniciar(String clave);
}
