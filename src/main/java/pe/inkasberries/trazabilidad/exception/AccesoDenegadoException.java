package pe.inkasberries.trazabilidad.exception;

/** El rol del usuario no tiene permiso para la operación solicitada (RF-02 / RNF-03). */
public class AccesoDenegadoException extends NegocioException {

    private static final long serialVersionUID = 1L;

    public AccesoDenegadoException(String mensaje) {
        super(mensaje);
    }
}
