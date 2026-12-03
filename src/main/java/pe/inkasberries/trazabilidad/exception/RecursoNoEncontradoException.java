package pe.inkasberries.trazabilidad.exception;

/** El registro solicitado no existe (ej. lote inexistente). */
public class RecursoNoEncontradoException extends NegocioException {

    private static final long serialVersionUID = 1L;

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
