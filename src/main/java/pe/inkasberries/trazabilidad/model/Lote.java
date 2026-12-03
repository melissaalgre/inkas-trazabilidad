package pe.inkasberries.trazabilidad.model;

import java.time.LocalDateTime;

/**
 * Entidad central de trazabilidad (tabla {@code lote}).
 * Responsabilidad única: representar el estado y los datos de origen del lote.
 */
public class Lote {

    private int id;
    private String codigo;
    private int idCampo;
    private int idVariedad;
    private int idCampana;
    private int idResponsable;
    private EstadoLote estado;
    private LocalDateTime fechaCreacion;
    private String observaciones;

    public Lote() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public int getIdCampo() { return idCampo; }
    public void setIdCampo(int idCampo) { this.idCampo = idCampo; }

    public int getIdVariedad() { return idVariedad; }
    public void setIdVariedad(int idVariedad) { this.idVariedad = idVariedad; }

    public int getIdCampana() { return idCampana; }
    public void setIdCampana(int idCampana) { this.idCampana = idCampana; }

    public int getIdResponsable() { return idResponsable; }
    public void setIdResponsable(int idResponsable) { this.idResponsable = idResponsable; }

    public EstadoLote getEstado() { return estado; }
    public void setEstado(EstadoLote estado) { this.estado = estado; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
}
