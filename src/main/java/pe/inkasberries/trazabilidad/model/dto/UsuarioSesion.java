package pe.inkasberries.trazabilidad.model.dto;

import pe.inkasberries.trazabilidad.model.RolUsuario;
import pe.inkasberries.trazabilidad.model.Usuario;

import java.io.Serializable;

/**
 * Datos mínimos del usuario autenticado que se guardan en la sesión HTTP.
 * No contiene el hash de contraseña (principio de mínimo dato expuesto).
 */
public final class UsuarioSesion implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int id;
    private final String nombre;
    private final String correo;
    private final RolUsuario rol;

    public UsuarioSesion(int id, String nombre, String correo, RolUsuario rol) {
        this.id = id;
        this.nombre = nombre;
        this.correo = correo;
        this.rol = rol;
    }

    /** Crea la representación de sesión a partir de la entidad. */
    public static UsuarioSesion desde(Usuario u) {
        return new UsuarioSesion(u.getId(), u.getNombre(), u.getCorreo(), u.getRol());
    }

    public int getId() { return id; }

    public String getNombre() { return nombre; }

    public String getCorreo() { return correo; }

    public RolUsuario getRol() { return rol; }

    /** @return iniciales para el avatar (ej. "María Fernández" → "MF"). */
    public String getIniciales() {
        if (nombre == null || nombre.isBlank()) {
            return "?";
        }
        String[] partes = nombre.trim().split("\\s+");
        String ini = partes[0].substring(0, 1);
        if (partes.length > 1) {
            ini += partes[partes.length - 1].substring(0, 1);
        }
        return ini.toUpperCase();
    }
}
