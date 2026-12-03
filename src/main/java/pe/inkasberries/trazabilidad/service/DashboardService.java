package pe.inkasberries.trazabilidad.service;

import pe.inkasberries.trazabilidad.model.dto.DashboardVista;

/** Caso de uso CU-09: consultar dashboard (RF-17). */
public interface DashboardService {

    DashboardVista construir();
}
