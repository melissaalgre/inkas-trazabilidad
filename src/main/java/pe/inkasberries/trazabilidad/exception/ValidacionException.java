package pe.inkasberries.trazabilidad.exception;

import com.google.common.collect.ImmutableList;

import java.util.List;

/** Datos de entrada incompletos o inconsistentes (RF-21). Agrupa todos los errores. */
public class ValidacionException extends NegocioException {

    private static final long serialVersionUID = 1L;

    private final List<String> errores;

    public ValidacionException(List<String> errores) {
        super(String.join(" ", errores));
        this.errores = ImmutableList.copyOf(errores);
    }

    public ValidacionException(String error) {
        this(ImmutableList.of(error));
    }

    public List<String> getErrores() {
        return errores;
    }
}
