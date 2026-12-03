package pe.inkasberries.trazabilidad.model;

/**
 * Roles del sistema (tabla {@code rol}). Se modelan como enum para que la
 * autorización sea verificada por el compilador y no por cadenas sueltas.
 */
public enum RolUsuario {
    ADMINISTRADOR("Administrador"),
    SUPERVISOR("Supervisor"),
    COSECHA("Encargado de Cosecha"),
    RECEPCION("Encargado de Recepción"),
    CALIDAD("Analista de Calidad"),
    PACKING("Encargado de Packing");

    private final String etiqueta;

    RolUsuario(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
