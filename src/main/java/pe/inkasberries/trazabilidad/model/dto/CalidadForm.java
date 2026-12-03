package pe.inkasberries.trazabilidad.model.dto;

import pe.inkasberries.trazabilidad.model.ResultadoCalidad;

import java.math.BigDecimal;

/** Datos del formulario de control de calidad. */
public class CalidadForm {

    private Integer idLote;
    private ResultadoCalidad resultado;
    private BigDecimal kgAprobados;
    private BigDecimal kgObservados;
    private BigDecimal kgRechazados;
    private String observaciones;

    public CalidadForm() {
    }

    public CalidadForm(Integer idLote, ResultadoCalidad resultado, BigDecimal kgAprobados,
                       BigDecimal kgObservados, BigDecimal kgRechazados, String observaciones) {
        this.idLote = idLote;
        this.resultado = resultado;
        this.kgAprobados = kgAprobados;
        this.kgObservados = kgObservados;
        this.kgRechazados = kgRechazados;
        this.observaciones = observaciones;
    }

    public Integer getIdLote() { return idLote; }
    public void setIdLote(Integer idLote) { this.idLote = idLote; }

    public ResultadoCalidad getResultado() { return resultado; }
    public void setResultado(ResultadoCalidad resultado) { this.resultado = resultado; }

    public BigDecimal getKgAprobados() { return kgAprobados; }
    public void setKgAprobados(BigDecimal kgAprobados) { this.kgAprobados = kgAprobados; }

    public BigDecimal getKgObservados() { return kgObservados; }
    public void setKgObservados(BigDecimal kgObservados) { this.kgObservados = kgObservados; }

    public BigDecimal getKgRechazados() { return kgRechazados; }
    public void setKgRechazados(BigDecimal kgRechazados) { this.kgRechazados = kgRechazados; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
}
