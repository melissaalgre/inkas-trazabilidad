package pe.inkasberries.trazabilidad.model.dto;

import com.google.common.collect.ImmutableList;
import pe.inkasberries.trazabilidad.model.EstadoLote;
import pe.inkasberries.trazabilidad.model.HistorialEstado;

import java.math.BigDecimal;
import java.util.List;

/**
 * Modelo de la vista Dashboard (CU-09 / RF-17). Todos los cálculos
 * (porcentajes, alturas de barras, gradiente de la dona) se hacen en el
 * servicio para que la vista sea solo HTML + CSS, sin JavaScript.
 */
public class DashboardVista {

    // ---------------------------------------------------------------- KPIs
    private int lotesActivos;
    private BigDecimal kgCosechaHoy = BigDecimal.ZERO;
    private Integer variacionCosechaPct;
    private int lotesEnCalidad;
    private BigDecimal kgEmpacadosHoy = BigDecimal.ZERO;
    private int lotesObservados;

    // ------------------------------------------------------------- Gráficos
    private List<BarraEtapa> barras = ImmutableList.of();
    private List<SegmentoEstado> segmentos = ImmutableList.of();
    private String gradienteDona = "var(--borde) 0% 100%";
    private int totalLotes;

    // ---------------------------------------------------- Alertas/actividad
    private List<Alerta> alertas = ImmutableList.of();
    private List<HistorialEstado> actividadReciente = ImmutableList.of();

    public int getLotesActivos() { return lotesActivos; }
    public void setLotesActivos(int lotesActivos) { this.lotesActivos = lotesActivos; }

    public BigDecimal getKgCosechaHoy() { return kgCosechaHoy; }
    public void setKgCosechaHoy(BigDecimal kgCosechaHoy) { this.kgCosechaHoy = kgCosechaHoy; }

    /** @return variación % de la cosecha de hoy vs. ayer; {@code null} si ayer no hubo cosecha. */
    public Integer getVariacionCosechaPct() { return variacionCosechaPct; }
    public void setVariacionCosechaPct(Integer variacionCosechaPct) { this.variacionCosechaPct = variacionCosechaPct; }

    public int getLotesEnCalidad() { return lotesEnCalidad; }
    public void setLotesEnCalidad(int lotesEnCalidad) { this.lotesEnCalidad = lotesEnCalidad; }

    public BigDecimal getKgEmpacadosHoy() { return kgEmpacadosHoy; }
    public void setKgEmpacadosHoy(BigDecimal kgEmpacadosHoy) { this.kgEmpacadosHoy = kgEmpacadosHoy; }

    public int getLotesObservados() { return lotesObservados; }
    public void setLotesObservados(int lotesObservados) { this.lotesObservados = lotesObservados; }

    public List<BarraEtapa> getBarras() { return barras; }
    public void setBarras(List<BarraEtapa> barras) { this.barras = ImmutableList.copyOf(barras); }

    public List<SegmentoEstado> getSegmentos() { return segmentos; }
    public void setSegmentos(List<SegmentoEstado> segmentos) { this.segmentos = ImmutableList.copyOf(segmentos); }

    /** @return valor CSS para {@code conic-gradient(...)} de la dona. */
    public String getGradienteDona() { return gradienteDona; }
    public void setGradienteDona(String gradienteDona) { this.gradienteDona = gradienteDona; }

    public int getTotalLotes() { return totalLotes; }
    public void setTotalLotes(int totalLotes) { this.totalLotes = totalLotes; }

    public List<Alerta> getAlertas() { return alertas; }
    public void setAlertas(List<Alerta> alertas) { this.alertas = ImmutableList.copyOf(alertas); }

    public List<HistorialEstado> getActividadReciente() { return actividadReciente; }
    public void setActividadReciente(List<HistorialEstado> actividadReciente) {
        this.actividadReciente = ImmutableList.copyOf(actividadReciente);
    }

    // =====================================================================

    /** Barra del gráfico "Producción por etapa". */
    public static class BarraEtapa {
        private final String etiqueta;
        private final BigDecimal kg;
        private final int altura;

        public BarraEtapa(String etiqueta, BigDecimal kg, int altura) {
            this.etiqueta = etiqueta;
            this.kg = kg;
            this.altura = altura;
        }

        public String getEtiqueta() { return etiqueta; }

        public BigDecimal getKg() { return kg; }

        /** @return altura relativa (0–100) respecto a la etapa con más kilos. */
        public int getAltura() { return altura; }
    }

    /** Segmento de la dona "Lotes por estado". */
    public static class SegmentoEstado {
        private final EstadoLote estado;
        private final int cantidad;
        private final double porcentaje;

        public SegmentoEstado(EstadoLote estado, int cantidad, double porcentaje) {
            this.estado = estado;
            this.cantidad = cantidad;
            this.porcentaje = porcentaje;
        }

        public EstadoLote getEstado() { return estado; }

        public int getCantidad() { return cantidad; }

        public double getPorcentaje() { return porcentaje; }
    }

    /** Alerta operativa mostrada en el dashboard. */
    public static class Alerta {
        private final String nivel;
        private final String titulo;
        private final String descripcion;
        private final String enlace;

        public Alerta(String nivel, String titulo, String descripcion, String enlace) {
            this.nivel = nivel;
            this.titulo = titulo;
            this.descripcion = descripcion;
            this.enlace = enlace;
        }

        /** @return "alta" o "media" (define el color del indicador). */
        public String getNivel() { return nivel; }

        public String getTitulo() { return titulo; }

        public String getDescripcion() { return descripcion; }

        /** @return ruta relativa al contexto, ej. "/lotes?estado=OBSERVADO". */
        public String getEnlace() { return enlace; }
    }
}
