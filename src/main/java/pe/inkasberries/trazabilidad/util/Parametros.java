package pe.inkasberries.trazabilidad.util;

import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Lectura segura de parámetros HTTP: nunca lanza excepciones por datos mal
 * formados; devuelve {@code null} y deja que el servicio informe el error.
 */
public final class Parametros {

    private static final int LARGO_MAX_NUMERO = 12;

    private Parametros() {
    }

    public static String texto(HttpServletRequest req, String nombre) {
        return StringUtils.trimToNull(req.getParameter(nombre));
    }

    public static Integer entero(HttpServletRequest req, String nombre) {
        String v = texto(req, nombre);
        if (v == null || v.length() > 9 || !NumberUtils.isDigits(v)) {
            return null;
        }
        return Integer.valueOf(v);
    }

    public static int entero(HttpServletRequest req, String nombre, int porDefecto) {
        Integer v = entero(req, nombre);
        return v == null ? porDefecto : v;
    }

    /** Acepta "1250.50" o "1250,50". */
    public static BigDecimal decimal(HttpServletRequest req, String nombre) {
        String v = texto(req, nombre);
        if (v == null || v.length() > LARGO_MAX_NUMERO) {
            return null;
        }
        v = v.replace(',', '.');
        return NumberUtils.isCreatable(v) && !v.contains("e") && !v.contains("E") && !v.startsWith("0x")
                ? new BigDecimal(v) : null;
    }

    /** Formato ISO (yyyy-MM-dd), que es el que envía {@code <input type="date">}. */
    public static LocalDate fecha(HttpServletRequest req, String nombre) {
        String v = texto(req, nombre);
        if (v == null) {
            return null;
        }
        try {
            return LocalDate.parse(v);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
