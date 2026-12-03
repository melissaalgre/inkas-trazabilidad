package pe.inkasberries.trazabilidad.security;

/** Permisos funcionales del sistema (RF-02). */
public enum Permiso {
    VER_DASHBOARD,
    VER_LOTES,
    GESTIONAR_LOTES,
    VER_COSECHA,
    REGISTRAR_COSECHA,
    EXPORTAR_REPORTES,
    VER_AUDITORIA,
    /** Ver las pantallas de recepción, calidad y packing. */
    VER_PROCESO,
    REGISTRAR_RECEPCION,
    REGISTRAR_CALIDAD,
    REGISTRAR_PACKING,
    VER_TRAZABILIDAD,
    VER_MONITOREO
}
