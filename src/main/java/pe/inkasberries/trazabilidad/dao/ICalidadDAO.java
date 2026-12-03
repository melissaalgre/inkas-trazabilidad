package pe.inkasberries.trazabilidad.dao;

import pe.inkasberries.trazabilidad.model.ControlCalidad;

import java.util.List;
import java.util.Optional;

/** Persistencia de los controles de calidad. */
public interface ICalidadDAO {

    int insertar(ControlCalidad control);

    /** @return controles del lote en orden cronológico */
    List<ControlCalidad> listarPorLote(int idLote);

    List<ControlCalidad> listarRecientes(int limite);

    /** @return la evaluación vigente (la más reciente) del lote */
    Optional<ControlCalidad> ultimoPorLote(int idLote);
}
