package pe.inkasberries.trazabilidad.exception;

/**
 * Error técnico de acceso a datos. Envuelve a {@link java.sql.SQLException}
 * para que las capas superiores no dependan de JDBC. Su detalle solo se
 * registra en el log; al usuario se le muestra un mensaje genérico.
 */
public class PersistenciaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
