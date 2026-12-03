package pe.inkasberries.trazabilidad.model;

import java.time.LocalDateTime;

/** Registro de una operación crítica (tabla {@code auditoria}, RF-20 / RNF-05). */
public class Auditoria {

    /** Acciones auditables del sistema. */
    public enum Accion {
        LOGIN, LOGIN_FALLIDO, LOGOUT, CREAR, ACTUALIZAR, CAMBIO_ESTADO, EXPORTAR
    }

    private int id;
    private Integer idUsuario;
    private String nombreUsuario;
    private LocalDateTime fechaHora;
    private Accion accion;
    private String entidad;
    private Integer registroId;
    private String detalle;
    private String ip;

    public Auditoria() {
    }

    public Auditoria(Integer idUsuario, Accion accion, String entidad, Integer registroId,
                     String detalle, String ip, LocalDateTime fechaHora) {
        this.idUsuario = idUsuario;
        this.accion = accion;
        this.entidad = entidad;
        this.registroId = registroId;
        this.detalle = detalle;
        this.ip = ip;
        this.fechaHora = fechaHora;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Integer getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Integer idUsuario) { this.idUsuario = idUsuario; }

    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }

    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }

    public Accion getAccion() { return accion; }
    public void setAccion(Accion accion) { this.accion = accion; }

    public String getEntidad() { return entidad; }
    public void setEntidad(String entidad) { this.entidad = entidad; }

    public Integer getRegistroId() { return registroId; }
    public void setRegistroId(Integer registroId) { this.registroId = registroId; }

    public String getDetalle() { return detalle; }
    public void setDetalle(String detalle) { this.detalle = detalle; }

    public String getIp() { return ip; }
    public void setIp(String ip) { this.ip = ip; }
}
