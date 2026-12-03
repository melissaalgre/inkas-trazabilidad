package pe.inkasberries.trazabilidad.service;

import pe.inkasberries.trazabilidad.model.dto.UsuarioSesion;

/** Caso de uso CU-01: autenticarse (RF-01). */
public interface AutenticacionService {

    /**
     * Verifica las credenciales.
     *
     * @param correo   correo ingresado
     * @param password contraseña en texto plano (solo en memoria; nunca se registra)
     * @param ip       IP de origen, para la auditoría
     * @return datos del usuario para la sesión
     * @throws pe.inkasberries.trazabilidad.exception.AutenticacionException si las credenciales no son válidas
     *                                                                     o la cuenta está bloqueada
     */
    UsuarioSesion autenticar(String correo, String password, String ip);

    /** Registra el cierre de sesión en la auditoría. */
    void registrarSalida(UsuarioSesion usuario, String ip);
}
