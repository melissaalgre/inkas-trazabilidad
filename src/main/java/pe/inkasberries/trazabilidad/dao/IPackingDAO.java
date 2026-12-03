package pe.inkasberries.trazabilidad.dao;

import pe.inkasberries.trazabilidad.model.Packing;

import java.util.List;

/** Persistencia de los registros de packing. */
public interface IPackingDAO {

    int insertar(Packing packing);

    List<Packing> listarPorLote(int idLote);

    List<Packing> listarRecientes(int limite);
}
