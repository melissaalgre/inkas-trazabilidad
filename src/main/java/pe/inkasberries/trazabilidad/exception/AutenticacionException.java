package pe.inkasberries.trazabilidad.exception;

/**
 * Credenciales inválidas o cuenta bloqueada. El mensaje es deliberadamente
 * genérico para no revelar si el correo existe (evita enumeración de usuarios).
 */
public class AutenticacionException extends NegocioException {

    private static final long serialVersionUID = 1L;

    public AutenticacionException(String mensaje) {
        super(mensaje);
    }
}
