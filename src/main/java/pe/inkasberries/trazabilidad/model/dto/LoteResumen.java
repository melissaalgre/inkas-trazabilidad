package pe.inkasberries.trazabilidad.model.dto;

import pe.inkasberries.trazabilidad.model.EstadoLote;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Vista de lectura de un lote con los datos de sus maestros ya resueltos
 * (fundo, campo, variedad, responsable) y los kilos cosechados acumulados.
 * Se usa en listados, detalle y reportes.
 */
public class LoteResumen {

    private int id;
    private String codigo;
    private int idFundo;
    private String fundo;
    private int idCampo;
    private String campo;
    private int idVariedad;
    private String variedad;
    private int idCampana;
    private String campana;
    private LocalDateTime fechaCreacion;
    private BigDecimal kgCosechados = BigDecimal.ZERO;
    private EstadoLote estado;
    private String responsable;
    private String observaciones;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public int getIdFundo() { return idFundo; }
    public void setIdFundo(int idFundo) { this.idFundo = idFundo; }

    public String getFundo() { return fundo; }
    public void setFundo(String fundo) { this.fundo = fundo; }

    public int getIdCampo() { return idCampo; }
    public void setIdCampo(int idCampo) { this.idCampo = idCampo; }

    public String getCampo() { return campo; }
    public void setCampo(String campo) { this.campo = campo; }

    public int getIdVariedad() { return idVariedad; }
    public void setIdVariedad(int idVariedad) { this.idVariedad = idVariedad; }

    public String getVariedad() { return variedad; }
    public void setVariedad(String variedad) { this.variedad = variedad; }

    public int getIdCampana() { return idCampana; }
    public void setIdCampana(int idCampana) { this.idCampana = idCampana; }

    public String getCampana() { return campana; }
    public void setCampana(String campana) { this.campana = campana; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public BigDecimal getKgCosechados() { return kgCosechados; }
    public void setKgCosechados(BigDecimal kgCosechados) {
        this.kgCosechados = kgCosechados == null ? BigDecimal.ZERO : kgCosechados;
    }

    public EstadoLote getEstado() { return estado; }
    public void setEstado(EstadoLote estado) { this.estado = estado; }

    public String getResponsable() { return responsable; }
    public void setResponsable(String responsable) { this.responsable = responsable; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
}
