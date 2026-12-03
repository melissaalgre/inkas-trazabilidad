package pe.inkasberries.trazabilidad.model;

/**
 * Resultado del control de calidad (RF-09 / RF-10). Cada resultado
 * corresponde al estado al que pasa el lote.
 */
public enum ResultadoCalidad {
    APROBADO("Aprobado", EstadoLote.APROBADO),
    OBSERVADO("Observado", EstadoLote.OBSERVADO),
    RECHAZADO("Rechazado", EstadoLote.RECHAZADO);

    private final String etiqueta;
    private final EstadoLote estadoResultante;

    ResultadoCalidad(String etiqueta, EstadoLote estadoResultante) {
        this.etiqueta = etiqueta;
        this.estadoResultante = estadoResultante;
    }

    public String getEtiqueta() { return etiqueta; }

    public String getCodigo() { return name(); }

    /** @return estado al que pasa el lote con este resultado */
    public EstadoLote getEstadoResultante() { return estadoResultante; }

    public String getClaseCss() { return estadoResultante.getClaseCss(); }

    /** @return el resultado o {@code null} si el texto no es válido */
    public static ResultadoCalidad desdeTexto(String valor) {
        if (valor == null) {
            return null;
        }
        for (ResultadoCalidad r : values()) {
            if (r.name().equalsIgnoreCase(valor.trim())) {
                return r;
            }
        }
        return null;
    }
}
