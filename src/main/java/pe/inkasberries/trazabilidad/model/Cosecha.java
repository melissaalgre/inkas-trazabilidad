package pe.inkasberries.trazabilidad.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Registro de recolección de un lote (tabla {@code cosecha}, RF-07). */
public class Cosecha {

    private int id;
    private int idLote;
    private int idUsuario;
    private LocalDate fecha;
    private Turno turno;
    private BigDecimal kgCosechados;
    private String observaciones;
    private LocalDateTime fechaRegistro;

    public Cosecha() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdLote() { return idLote; }
    public void setIdLote(int idLote) { this.idLote = idLote; }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }

    public Turno getTurno() { return turno; }
    public void setTurno(Turno turno) { this.turno = turno; }

    public BigDecimal getKgCosechados() { return kgCosechados; }
    public void setKgCosechados(BigDecimal kgCosechados) { this.kgCosechados = kgCosechados; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }
}
