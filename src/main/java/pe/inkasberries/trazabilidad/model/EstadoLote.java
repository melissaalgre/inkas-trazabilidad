package pe.inkasberries.trazabilidad.model;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Sets;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

/**
 * Estados por los que pasa un lote de arándanos (máquina de estados).
 *
 * <p>Centraliza las reglas de transición del proceso BPMN del Avance 2:
 * <pre>
 * REGISTRADO → EN_COSECHA → RECIBIDO → EN_CALIDAD → APROBADO → EMPACADO
 *                                         ├→ OBSERVADO → EN_CALIDAD | RECHAZADO
 *                                         └→ RECHAZADO
 * </pre>
 * Con esto se cumple la RF-11 (no avanzar a packing sin calidad permitida)
 * y el principio Abierto/Cerrado: agregar una etapa solo implica registrar
 * nuevas transiciones aquí, sin tocar los servicios.</p>
 */
public enum EstadoLote {

    REGISTRADO("Registrado", "registrado"),
    EN_COSECHA("En cosecha", "cosecha"),
    RECIBIDO("Recibido", "recibido"),
    EN_CALIDAD("En calidad", "calidad"),
    APROBADO("Aprobado", "aprobado"),
    OBSERVADO("Observado", "observado"),
    RECHAZADO("Rechazado", "rechazado"),
    EMPACADO("Empacado", "empacado");

    private static final Map<EstadoLote, Set<EstadoLote>> TRANSICIONES;

    static {
        Map<EstadoLote, Set<EstadoLote>> mapa = new EnumMap<>(EstadoLote.class);
        mapa.put(REGISTRADO, Sets.immutableEnumSet(EN_COSECHA));
        mapa.put(EN_COSECHA, Sets.immutableEnumSet(RECIBIDO));
        mapa.put(RECIBIDO, Sets.immutableEnumSet(EN_CALIDAD));
        mapa.put(EN_CALIDAD, Sets.immutableEnumSet(APROBADO, OBSERVADO, RECHAZADO));
        mapa.put(OBSERVADO, Sets.immutableEnumSet(EN_CALIDAD, RECHAZADO));
        mapa.put(APROBADO, Sets.immutableEnumSet(EMPACADO));
        mapa.put(RECHAZADO, Collections.emptySet());
        mapa.put(EMPACADO, Collections.emptySet());
        TRANSICIONES = ImmutableMap.copyOf(mapa);
    }

    private final String etiqueta;
    private final String claseCss;

    EstadoLote(String etiqueta, String claseCss) {
        this.etiqueta = etiqueta;
        this.claseCss = claseCss;
    }

    /** @return texto amigable para la interfaz (ej. "En calidad"). */
    public String getEtiqueta() {
        return etiqueta;
    }

    /** @return sufijo de clase CSS para el badge de estado. */
    public String getClaseCss() {
        return claseCss;
    }

    /** @return nombre técnico del estado (útil en JSP/EL). */
    public String getCodigo() {
        return name();
    }

    /**
     * Indica si el lote puede pasar del estado actual a {@code destino}.
     *
     * @param destino estado al que se desea cambiar
     * @return {@code true} si la transición está permitida
     */
    public boolean puedeTransicionarA(EstadoLote destino) {
        return destino != null && TRANSICIONES.get(this).contains(destino);
    }

    /** @return {@code true} si en este estado se pueden registrar cosechas (RF-07). */
    public boolean permiteCosecha() {
        return this == REGISTRADO || this == EN_COSECHA;
    }

    /** @return {@code true} si el lote puede ingresar a packing (RF-11). */
    public boolean permitePacking() {
        return this == APROBADO;
    }

    /** @return {@code true} si los datos generales del lote aún pueden editarse. */
    public boolean permiteEdicion() {
        return this == REGISTRADO;
    }

    /**
     * Etapa del proceso en la que se encuentra el lote, para la línea de
     * trazabilidad: 1 Registro, 2 Cosecha, 3 Recepción, 4 Calidad, 5 Packing.
     *
     * @return número de etapa (1–5)
     */
    public int getEtapa() {
        switch (this) {
            case REGISTRADO:
                return 1;
            case EN_COSECHA:
                return 2;
            case RECIBIDO:
                return 3;
            case EMPACADO:
                return 5;
            default:
                return 4;
        }
    }

    /** @return {@code true} si el lote ya no admite más cambios de estado. */
    public boolean esFinal() {
        return TRANSICIONES.get(this).isEmpty();
    }

    /** @return {@code true} si el lote sigue en proceso (no finalizado). */
    public boolean esActivo() {
        return !esFinal();
    }

    /**
     * Convierte un texto (por ejemplo, un parámetro HTTP) en estado de forma segura.
     *
     * @param valor nombre del estado
     * @return el estado o {@code null} si el texto no corresponde a ninguno
     */
    public static EstadoLote desdeTexto(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        for (EstadoLote e : values()) {
            if (e.name().equalsIgnoreCase(valor.trim())) {
                return e;
            }
        }
        return null;
    }
}
