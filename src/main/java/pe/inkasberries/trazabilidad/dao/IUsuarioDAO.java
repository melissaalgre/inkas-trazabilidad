package pe.inkasberries.trazabilidad.dao;

import pe.inkasberries.trazabilidad.model.Usuario;

import java.util.Optional;

/** Acceso a datos de usuarios (en este avance: solo lo necesario para autenticación). */
public interface IUsuarioDAO {

    /**
     * @param correo correo normalizado (minúsculas, sin espacios)
     * @return el usuario si existe
     */
    Optional<Usuario> buscarPorCorreo(String correo);

    /** Registra la fecha y hora del último acceso exitoso. */
    void registrarAcceso(int idUsuario);
}
