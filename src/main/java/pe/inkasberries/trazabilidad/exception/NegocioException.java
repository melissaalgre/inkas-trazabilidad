package pe.inkasberries.trazabilidad.exception;

/**
 * Excepción base de la capa de servicio. Su mensaje es SEGURO para mostrarse
 * al usuario (no contiene trazas ni datos técnicos, RNF-07).
 */
public class NegocioException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public NegocioException(String mensaje) {
        super(mensaje);
    }
}
