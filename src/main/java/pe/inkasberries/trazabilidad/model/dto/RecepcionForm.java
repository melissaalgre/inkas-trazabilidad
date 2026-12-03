package pe.inkasberries.trazabilidad.model.dto;

import pe.inkasberries.trazabilidad.model.CondicionRecepcion;

import java.math.BigDecimal;

/** Datos del formulario de recepción en planta. */
public class RecepcionForm {

    private Integer idLote;
    private BigDecimal kgRecibidos;
    private CondicionRecepcion condicion;
    private String observaciones;

    public RecepcionForm() {
    }

    public RecepcionForm(Integer idLote, BigDecimal kgRecibidos, CondicionRecepcion condicion, String observaciones) {
        this.idLote = idLote;
        this.kgRecibidos = kgRecibidos;
        this.condicion = condicion;
        this.observaciones = observaciones;
    }

    public Integer getIdLote() { return idLote; }
    public void setIdLote(Integer idLote) { this.idLote = idLote; }

    public BigDecimal getKgRecibidos() { return kgRecibidos; }
    public void setKgRecibidos(BigDecimal kgRecibidos) { this.kgRecibidos = kgRecibidos; }

    public CondicionRecepcion getCondicion() { return condicion; }
    public void setCondicion(CondicionRecepcion condicion) { this.condicion = condicion; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
}
