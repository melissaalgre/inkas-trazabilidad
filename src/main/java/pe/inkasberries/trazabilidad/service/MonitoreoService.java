package pe.inkasberries.trazabilidad.service;

import pe.inkasberries.trazabilidad.monitoreo.EstadoSalud;

/** Monitoreo de salud y rendimiento (pantalla Monitoreo y endpoint /health). */
public interface MonitoreoService {

    /** @return estado completo: BD, pool, memoria, hilos, métricas y alertas */
    EstadoSalud estado();
}
