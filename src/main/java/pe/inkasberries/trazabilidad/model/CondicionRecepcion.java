package pe.inkasberries.trazabilidad.model;

/** Condición física en la que llega el lote a planta (RF-08). */
public enum CondicionRecepcion {
    BUENA("Buena"),
    REGULAR("Regular"),
    MALA("Mala");

    private final String etiqueta;

    CondicionRecepcion(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() { return etiqueta; }

    public String getCodigo() { return name(); }

    /** @return la condición o {@code null} si el texto no es válido */
    public static CondicionRecepcion desdeTexto(String valor) {
        if (valor == null) {
            return null;
        }
        for (CondicionRecepcion c : values()) {
            if (c.name().equalsIgnoreCase(valor.trim())) {
                return c;
            }
        }
        return null;
    }
}
