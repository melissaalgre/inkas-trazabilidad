package pe.inkasberries.trazabilidad.service;

/** Genera el código único de un lote (RF-05). */
public interface GeneradorCodigoLote {

    /** @return siguiente código disponible, por ejemplo {@code LO-2026-013} */
    String siguiente();
}
