package pe.inkasberries.trazabilidad.service;

import pe.inkasberries.trazabilidad.model.dto.TrazabilidadVista;

/** CU-08: consultar la trazabilidad completa de un lote (RF-15). */
public interface TrazabilidadService {

    /**
     * @param codigo código del lote, ej. LO-2026-001 (se aceptan minúsculas y espacios)
     * @throws pe.inkasberries.trazabilidad.exception.ValidacionException si el formato no es válido
     * @throws pe.inkasberries.trazabilidad.exception.RecursoNoEncontradoException si no existe
     */
    TrazabilidadVista porCodigo(String codigo);

    TrazabilidadVista porId(int idLote);
}
