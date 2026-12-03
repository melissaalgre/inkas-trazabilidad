package pe.inkasberries.trazabilidad.dao;

import pe.inkasberries.trazabilidad.model.Auditoria;

import java.util.List;

/** Bitácora de operaciones críticas (solo inserción y lectura: no hay update ni delete). */
public interface IAuditoriaDAO {

    void registrar(Auditoria auditoria);

    List<Auditoria> listarRecientes(int limite);

    /** @return cantidad de registros de esa acción desde la fecha indicada (métrica de monitoreo) */
    int contarDesde(Auditoria.Accion accion, java.time.LocalDateTime desde);
}
