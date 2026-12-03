package pe.inkasberries.trazabilidad.exception;

/** Se violó una restricción UNIQUE (ej. dos lotes con el mismo código). */
public class CodigoDuplicadoException extends PersistenciaException {

    private static final long serialVersionUID = 1L;

    public CodigoDuplicadoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
