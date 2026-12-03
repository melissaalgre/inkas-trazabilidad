package pe.inkasberries.trazabilidad.util;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Funciones EL para formatear datos en las JSP (declaradas en
 * {@code WEB-INF/tld/inkas.tld}). Ejemplo: {@code ${f:kg(lote.kgCosechados)}}.
 */
public final class FuncionesVista {

    private static final ZoneId ZONA = ZoneId.of("America/Lima");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    private FuncionesVista() {
    }

    public static String fecha(LocalDate fecha) {
        return fecha == null ? "" : fecha.format(FECHA);
    }

    public static String fechaCorta(LocalDateTime fechaHora) {
        return fechaHora == null ? "" : fechaHora.format(FECHA);
    }

    public static String fechaHora(LocalDateTime fechaHora) {
        return fechaHora == null ? "" : fechaHora.format(FECHA_HORA);
    }

    public static String hora(LocalDateTime fechaHora) {
        return fechaHora == null ? "" : fechaHora.format(HORA);
    }

    /** @return fecha en formato ISO para el atributo {@code value} de un input date. */
    public static String iso(LocalDate fecha) {
        return fecha == null ? "" : fecha.toString();
    }

    public static String hoyIso() {
        return LocalDate.now(ZONA).toString();
    }

    /** @return kilos con separador de miles, ej. 25430 → "25,430"; 1250.5 → "1,250.5". */
    public static String kg(BigDecimal valor) {
        DecimalFormat f = new DecimalFormat("#,##0.##", DecimalFormatSymbols.getInstance(Locale.US));
        return f.format(valor == null ? BigDecimal.ZERO : valor);
    }

    /** @return tiempo relativo legible: "Hace 25 min", "Hace 2 horas", "Ayer", "Hace 3 días". */
    public static String hace(LocalDateTime momento) {
        if (momento == null) {
            return "";
        }
        LocalDateTime ahora = LocalDateTime.now(ZONA);
        long minutos = Duration.between(momento, ahora).toMinutes();
        if (minutos < 1) {
            return "Hace un momento";
        }
        if (minutos < 60) {
            return "Hace " + minutos + " min";
        }
        long horas = minutos / 60;
        if (horas < 24) {
            return horas == 1 ? "Hace 1 hora" : "Hace " + horas + " horas";
        }
        long dias = horas / 24;
        return dias == 1 ? "Ayer" : "Hace " + dias + " días";
    }

    /** @return {@code true} si la colección contiene el elemento (útil para permisos). */
    public static boolean contiene(java.util.Collection<?> coleccion, Object elemento) {
        return coleccion != null && coleccion.contains(elemento);
    }
}
