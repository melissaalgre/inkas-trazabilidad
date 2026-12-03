package pe.inkasberries.trazabilidad.model.dto;

import pe.inkasberries.trazabilidad.model.Turno;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Vista de lectura de una cosecha con el código de lote y el responsable. */
public class CosechaDetalle {

    private int id;
    private int idLote;
    private String codigoLote;
    private String variedad;
    private LocalDate fecha;
    private Turno turno;
    private BigDecimal kgCosechados;
    private String responsable;
    private String observaciones;
    private LocalDateTime fechaRegistro;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdLote() { return idLote; }
    public void setIdLote(int idLote) { this.idLote = idLote; }

    public String getCodigoLote() { return codigoLote; }
    public void setCodigoLote(String codigoLote) { this.codigoLote = codigoLote; }

    public String getVariedad() { return variedad; }
    public void setVariedad(String variedad) { this.variedad = variedad; }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }

    public Turno getTurno() { return turno; }
    public void setTurno(Turno turno) { this.turno = turno; }

    public BigDecimal getKgCosechados() { return kgCosechados; }
    public void setKgCosechados(BigDecimal kgCosechados) { this.kgCosechados = kgCosechados; }

    public String getResponsable() { return responsable; }
    public void setResponsable(String responsable) { this.responsable = responsable; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }
}
