package pe.inkasberries.trazabilidad.dao;

import pe.inkasberries.trazabilidad.model.EstadoLote;
import pe.inkasberries.trazabilidad.model.dto.TotalesEtapa;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

/** Consultas agregadas para el dashboard (RF-17). */
public interface IIndicadorDAO {

    Map<EstadoLote, Integer> contarLotesPorEstado();

    BigDecimal kgCosechadosEn(LocalDate fecha);

    BigDecimal kgEmpacadosEn(LocalDate fecha);

    TotalesEtapa totalesPorEtapa();

    /**
     * @param limite fecha tope de la primera cosecha
     * @return lotes en cosecha cuya primera cosecha fue en o antes de {@code limite} (aún sin recepción)
     */
    int contarLotesEnCosechaDesde(LocalDate limite);
}
