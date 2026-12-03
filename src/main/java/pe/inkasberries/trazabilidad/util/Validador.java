package pe.inkasberries.trazabilidad.util;

import org.apache.commons.lang3.StringUtils;
import pe.inkasberries.trazabilidad.exception.ValidacionException;

import java.util.ArrayList;
import java.util.List;

/**
 * Acumula errores de validación para mostrarlos todos juntos al usuario
 * (RF-21) en lugar de detenerse en el primero.
 *
 * <pre>
 * new Validador()
 *     .requerido(form.getIdCampo(), "Seleccione el campo.")
 *     .largoMaximo(form.getObservaciones(), 500, "Las observaciones")
 *     .validar();
 * </pre>
 */
public final class Validador {

    private final List<String> errores = new ArrayList<>();

    public Validador requerido(Object valor, String mensaje) {
        boolean vacio = valor == null || (valor instanceof String s && StringUtils.isBlank(s));
        if (vacio) {
            errores.add(mensaje);
        }
        return this;
    }

    public Validador condicion(boolean valido, String mensaje) {
        if (!valido) {
            errores.add(mensaje);
        }
        return this;
    }

    public Validador largoMaximo(String valor, int maximo, String campo) {
        if (StringUtils.length(StringUtils.trim(valor)) > maximo) {
            errores.add(campo + " no debe superar los " + maximo + " caracteres.");
        }
        return this;
    }

    public boolean tieneErrores() {
        return !errores.isEmpty();
    }

    /** @throws ValidacionException si se acumuló al menos un error */
    public void validar() {
        if (tieneErrores()) {
            throw new ValidacionException(errores);
        }
    }
}
