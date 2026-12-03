package pe.inkasberries.trazabilidad.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/** Evaluación de calidad de un lote (tabla {@code control_calidad}, RF-09 / RF-10). */
public class ControlCalidad {

    private int id;
    private int idLote;
    private int idUsuario;
    private LocalDateTime fechaControl;
    private ResultadoCalidad resultado;
    private BigDecimal kgAprobados = BigDecimal.ZERO;
    private BigDecimal kgObservados = BigDecimal.ZERO;
    private BigDecimal kgRechazados = BigDecimal.ZERO;
    private BigDecimal porcentajeCalidad;
    private String observaciones;
    private String codigoLote;
    private String responsable;

    /** @return suma de kilos evaluados */
    public BigDecimal getKgEvaluados() {
        return kgAprobados.add(kgObservados).add(kgRechazados);
    }

    /**
     * Calcula el % de calidad = aprobados / evaluados × 100 (2 decimales).
     *
     * @return porcentaje o 0 si no hay kilos evaluados
     */
    public static BigDecimal calcularPorcentaje(BigDecimal aprobados, BigDecimal evaluados) {
        if (evaluados == null || evaluados.signum() == 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        return aprobados.multiply(BigDecimal.valueOf(100)).divide(evaluados, 2, RoundingMode.HALF_UP);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdLote() { return idLote; }
    public void setIdLote(int idLote) { this.idLote = idLote; }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public LocalDateTime getFechaControl() { return fechaControl; }
    public void setFechaControl(LocalDateTime fechaControl) { this.fechaControl = fechaControl; }

    public ResultadoCalidad getResultado() { return resultado; }
    public void setResultado(ResultadoCalidad resultado) { this.resultado = resultado; }

    public BigDecimal getKgAprobados() { return kgAprobados; }
    public void setKgAprobados(BigDecimal v) { this.kgAprobados = v == null ? BigDecimal.ZERO : v; }

    public BigDecimal getKgObservados() { return kgObservados; }
    public void setKgObservados(BigDecimal v) { this.kgObservados = v == null ? BigDecimal.ZERO : v; }

    public BigDecimal getKgRechazados() { return kgRechazados; }
    public void setKgRechazados(BigDecimal v) { this.kgRechazados = v == null ? BigDecimal.ZERO : v; }

    public BigDecimal getPorcentajeCalidad() { return porcentajeCalidad; }
    public void setPorcentajeCalidad(BigDecimal porcentajeCalidad) { this.porcentajeCalidad = porcentajeCalidad; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public String getCodigoLote() { return codigoLote; }
    public void setCodigoLote(String codigoLote) { this.codigoLote = codigoLote; }

    public String getResponsable() { return responsable; }
    public void setResponsable(String responsable) { this.responsable = responsable; }
}
