package pe.inkasberries.trazabilidad.dao;

import pe.inkasberries.trazabilidad.model.Cosecha;
import pe.inkasberries.trazabilidad.model.dto.CosechaDetalle;

import java.util.List;

/** Operaciones de persistencia de {@link Cosecha}. */
public interface ICosechaDAO {

    /** @return id generado */
    int insertar(Cosecha cosecha);

    List<CosechaDetalle> listarPorLote(int idLote);

    List<CosechaDetalle> listarRecientes(int limite);
}
