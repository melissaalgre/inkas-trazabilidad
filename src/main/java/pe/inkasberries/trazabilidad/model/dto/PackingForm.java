package pe.inkasberries.trazabilidad.model.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Datos del formulario de packing. */
public class PackingForm {

    private Integer idLote;
    private LocalDate fecha;
    private BigDecimal kgProcesados;
    private BigDecimal kgEmpacados;
    private String presentacion;
    private String observaciones;

    public PackingForm() {
    }

    public PackingForm(Integer idLote, LocalDate fecha, BigDecimal kgProcesados, BigDecimal kgEmpacados,
                       String presentacion, String observaciones) {
        this.idLote = idLote;
        this.fecha = fecha;
        this.kgProcesados = kgProcesados;
        this.kgEmpacados = kgEmpacados;
        this.presentacion = presentacion;
        this.observaciones = observaciones;
    }

    public Integer getIdLote() { return idLote; }
    public void setIdLote(Integer idLote) { this.idLote = idLote; }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }

    public BigDecimal getKgProcesados() { return kgProcesados; }
    public void setKgProcesados(BigDecimal kgProcesados) { this.kgProcesados = kgProcesados; }

    public BigDecimal getKgEmpacados() { return kgEmpacados; }
    public void setKgEmpacados(BigDecimal kgEmpacados) { this.kgEmpacados = kgEmpacados; }

    public String getPresentacion() { return presentacion; }
    public void setPresentacion(String presentacion) { this.presentacion = presentacion; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
}
