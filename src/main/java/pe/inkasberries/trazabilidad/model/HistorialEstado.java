package pe.inkasberries.trazabilidad.model;

import java.time.LocalDateTime;

/**
 * Cambio de estado de un lote (tabla {@code historial_estado}, RF-14).
 * Conserva quién, cuándo y qué cambió.
 */
public class HistorialEstado {

    private int id;
    private int idLote;
    private String codigoLote;
    private int idUsuario;
    private String nombreUsuario;
    private EstadoLote estadoAnterior;
    private EstadoLote estadoNuevo;
    private LocalDateTime fechaHora;
    private String observacion;

    public HistorialEstado() {
    }

    public HistorialEstado(int idLote, int idUsuario, EstadoLote estadoAnterior,
                           EstadoLote estadoNuevo, LocalDateTime fechaHora, String observacion) {
        this.idLote = idLote;
        this.idUsuario = idUsuario;
        this.estadoAnterior = estadoAnterior;
        this.estadoNuevo = estadoNuevo;
        this.fechaHora = fechaHora;
        this.observacion = observacion;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdLote() { return idLote; }
    public void setIdLote(int idLote) { this.idLote = idLote; }

    public String getCodigoLote() { return codigoLote; }
    public void setCodigoLote(String codigoLote) { this.codigoLote = codigoLote; }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }

    public EstadoLote getEstadoAnterior() { return estadoAnterior; }
    public void setEstadoAnterior(EstadoLote estadoAnterior) { this.estadoAnterior = estadoAnterior; }

    public EstadoLote getEstadoNuevo() { return estadoNuevo; }
    public void setEstadoNuevo(EstadoLote estadoNuevo) { this.estadoNuevo = estadoNuevo; }

    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }

    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }
}
