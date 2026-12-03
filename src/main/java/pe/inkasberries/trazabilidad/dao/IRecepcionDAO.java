package pe.inkasberries.trazabilidad.dao;

import pe.inkasberries.trazabilidad.model.Recepcion;

import java.math.BigDecimal;
import java.util.List;

/** Persistencia de las recepciones en planta. */
public interface IRecepcionDAO {

    int insertar(Recepcion recepcion);

    List<Recepcion> listarPorLote(int idLote);

    List<Recepcion> listarRecientes(int limite);

    /** @return kilos recibidos acumulados del lote */
    BigDecimal totalKgPorLote(int idLote);
}
