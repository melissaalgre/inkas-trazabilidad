package pe.inkasberries.trazabilidad.service.impl;

import pe.inkasberries.trazabilidad.dao.IHistorialEstadoDAO;
import pe.inkasberries.trazabilidad.dao.IIndicadorDAO;
import pe.inkasberries.trazabilidad.model.EstadoLote;
import pe.inkasberries.trazabilidad.model.dto.DashboardVista;
import pe.inkasberries.trazabilidad.model.dto.DashboardVista.Alerta;
import pe.inkasberries.trazabilidad.model.dto.DashboardVista.BarraEtapa;
import pe.inkasberries.trazabilidad.model.dto.DashboardVista.SegmentoEstado;
import pe.inkasberries.trazabilidad.model.dto.TotalesEtapa;
import pe.inkasberries.trazabilidad.service.DashboardService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Calcula los indicadores del dashboard. Todo el cálculo visual (alturas
 * de barras y gradiente de la dona) se hace aquí, así la vista queda en
 * HTML + CSS puro.
 */
public class DashboardServiceImpl implements DashboardService {

    static final int DIAS_ALERTA_COSECHA = 2;
    private static final int ACTIVIDAD_RECIENTE = 5;

    private final IIndicadorDAO indicadorDAO;
    private final IHistorialEstadoDAO historialDAO;
    private final Clock reloj;

    public DashboardServiceImpl(IIndicadorDAO indicadorDAO, IHistorialEstadoDAO historialDAO, Clock reloj) {
        this.indicadorDAO = indicadorDAO;
        this.historialDAO = historialDAO;
        this.reloj = reloj;
    }

    @Override
    public DashboardVista construir() {
        LocalDate hoy = LocalDate.now(reloj);
        Map<EstadoLote, Integer> porEstado = indicadorDAO.contarLotesPorEstado();

        DashboardVista v = new DashboardVista();
        v.setLotesActivos(porEstado.entrySet().stream()
                .filter(e -> e.getKey().esActivo()).mapToInt(Map.Entry::getValue).sum());
        v.setLotesEnCalidad(porEstado.getOrDefault(EstadoLote.EN_CALIDAD, 0));
        v.setLotesObservados(porEstado.getOrDefault(EstadoLote.OBSERVADO, 0));

        BigDecimal kgHoy = indicadorDAO.kgCosechadosEn(hoy);
        BigDecimal kgAyer = indicadorDAO.kgCosechadosEn(hoy.minusDays(1));
        v.setKgCosechaHoy(kgHoy);
        v.setVariacionCosechaPct(variacionPorcentual(kgHoy, kgAyer));
        v.setKgEmpacadosHoy(indicadorDAO.kgEmpacadosEn(hoy));

        v.setBarras(calcularBarras(indicadorDAO.totalesPorEtapa()));
        calcularDona(v, porEstado);
        v.setAlertas(calcularAlertas(v.getLotesObservados(),
                indicadorDAO.contarLotesEnCosechaDesde(hoy.minusDays(DIAS_ALERTA_COSECHA))));
        v.setActividadReciente(historialDAO.listarRecientes(ACTIVIDAD_RECIENTE));
        return v;
    }

    /** @return % de variación redondeado, o {@code null} si no hay base de comparación. */
    static Integer variacionPorcentual(BigDecimal actual, BigDecimal anterior) {
        if (anterior == null || anterior.signum() == 0) {
            return null;
        }
        return actual.subtract(anterior)
                .multiply(BigDecimal.valueOf(100))
                .divide(anterior, 0, RoundingMode.HALF_UP)
                .intValue();
    }

    static List<BarraEtapa> calcularBarras(TotalesEtapa t) {
        BigDecimal max = Stream.of(t.getKgCosechados(), t.getKgRecibidos(), t.getKgAprobados(), t.getKgEmpacados())
                .max(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
        List<BarraEtapa> barras = new ArrayList<>();
        barras.add(new BarraEtapa("Cosecha", t.getKgCosechados(), altura(t.getKgCosechados(), max)));
        barras.add(new BarraEtapa("Recepción", t.getKgRecibidos(), altura(t.getKgRecibidos(), max)));
        barras.add(new BarraEtapa("Calidad aprob.", t.getKgAprobados(), altura(t.getKgAprobados(), max)));
        barras.add(new BarraEtapa("Empaque", t.getKgEmpacados(), altura(t.getKgEmpacados(), max)));
        return barras;
    }

    private static int altura(BigDecimal valor, BigDecimal max) {
        if (max.signum() == 0 || valor.signum() == 0) {
            return 0;
        }
        int pct = valor.multiply(BigDecimal.valueOf(100)).divide(max, 0, RoundingMode.HALF_UP).intValue();
        return Math.max(pct, 3); // una barra con datos siempre es visible
    }

    /** Arma los segmentos y el {@code conic-gradient} de la dona. */
    static void calcularDona(DashboardVista v, Map<EstadoLote, Integer> porEstado) {
        int total = porEstado.values().stream().mapToInt(Integer::intValue).sum();
        v.setTotalLotes(total);
        if (total == 0) {
            return;
        }
        List<SegmentoEstado> segmentos = new ArrayList<>();
        StringBuilder gradiente = new StringBuilder();
        double acumulado = 0;
        for (EstadoLote estado : EstadoLote.values()) {
            int cantidad = porEstado.getOrDefault(estado, 0);
            if (cantidad == 0) {
                continue;
            }
            double pct = cantidad * 100.0 / total;
            segmentos.add(new SegmentoEstado(estado, cantidad, pct));
            if (gradiente.length() > 0) {
                gradiente.append(", ");
            }
            gradiente.append(String.format(Locale.ROOT, "var(--estado-%s) %.2f%% %.2f%%",
                    estado.getClaseCss(), acumulado, acumulado + pct));
            acumulado += pct;
        }
        v.setSegmentos(segmentos);
        v.setGradienteDona(gradiente.toString());
    }

    static List<Alerta> calcularAlertas(int observados, int enCosechaSinRecepcion) {
        List<Alerta> alertas = new ArrayList<>();
        if (observados > 0) {
            alertas.add(new Alerta("alta",
                    observados + (observados == 1 ? " lote observado" : " lotes observados") + " en calidad",
                    "Revisar observaciones pendientes antes de continuar el proceso.",
                    "/lotes?estado=OBSERVADO"));
        }
        if (enCosechaSinRecepcion > 0) {
            alertas.add(new Alerta("media",
                    enCosechaSinRecepcion + (enCosechaSinRecepcion == 1 ? " lote" : " lotes")
                            + " en cosecha hace " + DIAS_ALERTA_COSECHA + "+ días",
                    "Coordinar su traslado a planta para la recepción.",
                    "/lotes?estado=EN_COSECHA"));
        }
        return alertas;
    }
}
