package pe.inkasberries.trazabilidad.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Ingreso de un lote a planta (tabla {@code recepcion}, RF-08).
 * {@code codigoLote} y {@code responsable} solo se llenan en consultas.
 */
public class Recepcion {

    private int id;
    private int idLote;
    private int idUsuario;
    private LocalDateTime fechaHora;
    private BigDecimal kgRecibidos;
    private CondicionRecepcion condicion;
    private String observaciones;
    private String codigoLote;
    private String responsable;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdLote() { return idLote; }
    public void setIdLote(int idLote) { this.idLote = idLote; }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }

    public BigDecimal getKgRecibidos() { return kgRecibidos; }
    public void setKgRecibidos(BigDecimal kgRecibidos) { this.kgRecibidos = kgRecibidos; }

    public CondicionRecepcion getCondicion() { return condicion; }
    public void setCondicion(CondicionRecepcion condicion) { this.condicion = condicion; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public String getCodigoLote() { return codigoLote; }
    public void setCodigoLote(String codigoLote) { this.codigoLote = codigoLote; }

    public String getResponsable() { return responsable; }
    public void setResponsable(String responsable) { this.responsable = responsable; }
}
