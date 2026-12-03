package pe.inkasberries.trazabilidad.exception;

/** Se intentó una operación que viola una regla de negocio (ej. transición de estado inválida). */
public class ReglaNegocioException extends NegocioException {

    private static final long serialVersionUID = 1L;

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
