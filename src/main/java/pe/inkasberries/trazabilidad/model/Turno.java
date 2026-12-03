package pe.inkasberries.trazabilidad.model;

/** Turnos de cosecha (RF-07). */
public enum Turno {
    MANANA("Mañana"),
    TARDE("Tarde"),
    NOCHE("Noche");

    private final String etiqueta;

    Turno(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public String getCodigo() {
        return name();
    }

    /**
     * @param valor texto recibido del formulario
     * @return turno correspondiente o {@code null} si no es válido
     */
    public static Turno desdeTexto(String valor) {
        if (valor == null) {
            return null;
        }
        for (Turno t : values()) {
            if (t.name().equalsIgnoreCase(valor.trim())) {
                return t;
            }
        }
        return null;
    }
}
