package pe.inkasberries.trazabilidad.model.dto;

import pe.inkasberries.trazabilidad.model.Turno;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Datos capturados en el formulario de registro de cosecha (RF-07). */
public class CosechaForm {

    private Integer idLote;
    private LocalDate fecha;
    private Turno turno;
    private BigDecimal kgCosechados;
    private String observaciones;

    public CosechaForm() {
    }

    public CosechaForm(Integer idLote, LocalDate fecha, Turno turno, BigDecimal kgCosechados, String observaciones) {
        this.idLote = idLote;
        this.fecha = fecha;
        this.turno = turno;
        this.kgCosechados = kgCosechados;
        this.observaciones = observaciones;
    }

    public Integer getIdLote() { return idLote; }
    public void setIdLote(Integer idLote) { this.idLote = idLote; }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }

    public Turno getTurno() { return turno; }
    public void setTurno(Turno turno) { this.turno = turno; }

    public BigDecimal getKgCosechados() { return kgCosechados; }
    public void setKgCosechados(BigDecimal kgCosechados) { this.kgCosechados = kgCosechados; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
}
