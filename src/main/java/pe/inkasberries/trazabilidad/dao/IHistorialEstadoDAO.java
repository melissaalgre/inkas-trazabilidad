package pe.inkasberries.trazabilidad.dao;

import pe.inkasberries.trazabilidad.model.HistorialEstado;

import java.util.List;

/** Historial de cambios de estado de los lotes (RF-14 / RF-15). */
public interface IHistorialEstadoDAO {

    void registrar(HistorialEstado historial);

    /** @return historial del lote en orden cronológico ascendente. */
    List<HistorialEstado> listarPorLote(int idLote);

    /** @return últimos cambios de estado de todos los lotes (más reciente primero). */
    List<HistorialEstado> listarRecientes(int limite);
}
