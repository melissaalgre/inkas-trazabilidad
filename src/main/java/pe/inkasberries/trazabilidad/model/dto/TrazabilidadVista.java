package pe.inkasberries.trazabilidad.model.dto;

import com.google.common.collect.ImmutableList;
import pe.inkasberries.trazabilidad.model.ControlCalidad;
import pe.inkasberries.trazabilidad.model.HistorialEstado;
import pe.inkasberries.trazabilidad.model.Packing;
import pe.inkasberries.trazabilidad.model.Recepcion;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Recorrido completo de un lote, del campo al empaque (CU-08 / RF-15):
 * datos de origen, cada etapa registrada, historial y balance de kilos.
 */
public class TrazabilidadVista {

    private final LoteResumen lote;
    private final List<CosechaDetalle> cosechas;
    private final List<Recepcion> recepciones;
    private final List<ControlCalidad> controles;
    private final List<Packing> packings;
    private final List<HistorialEstado> historial;

    public TrazabilidadVista(LoteResumen lote, List<CosechaDetalle> cosechas, List<Recepcion> recepciones,
                             List<ControlCalidad> controles, List<Packing> packings, List<HistorialEstado> historial) {
        this.lote = lote;
        this.cosechas = ImmutableList.copyOf(cosechas);
        this.recepciones = ImmutableList.copyOf(recepciones);
        this.controles = ImmutableList.copyOf(controles);
        this.packings = ImmutableList.copyOf(packings);
        this.historial = ImmutableList.copyOf(historial);
    }

    public LoteResumen getLote() { return lote; }
    public List<CosechaDetalle> getCosechas() { return cosechas; }
    public List<Recepcion> getRecepciones() { return recepciones; }
    public List<ControlCalidad> getControles() { return controles; }
    public List<Packing> getPackings() { return packings; }
    public List<HistorialEstado> getHistorial() { return historial; }

    public BigDecimal getKgCosechados() {
        return cosechas.stream().map(CosechaDetalle::getKgCosechados).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getKgRecibidos() {
        return recepciones.stream().map(Recepcion::getKgRecibidos).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** @return kilos aprobados en la ÚLTIMA evaluación de calidad (la vigente) */
    public BigDecimal getKgAprobados() {
        return controles.isEmpty() ? BigDecimal.ZERO : controles.get(controles.size() - 1).getKgAprobados();
    }

    public BigDecimal getKgEmpacados() {
        return packings.stream().map(Packing::getKgEmpacados).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** @return % de kilos cosechados que terminaron empacados (rendimiento total) */
    public BigDecimal getRendimientoTotal() {
        BigDecimal cos = getKgCosechados();
        if (cos.signum() == 0) {
            return BigDecimal.ZERO;
        }
        return getKgEmpacados().multiply(BigDecimal.valueOf(100)).divide(cos, 1, RoundingMode.HALF_UP);
    }
}
