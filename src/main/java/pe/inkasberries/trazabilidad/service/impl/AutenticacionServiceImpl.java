package pe.inkasberries.trazabilidad.service.impl;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pe.inkasberries.trazabilidad.dao.IUsuarioDAO;
import pe.inkasberries.trazabilidad.exception.AutenticacionException;
import pe.inkasberries.trazabilidad.exception.ValidacionException;
import pe.inkasberries.trazabilidad.model.Auditoria.Accion;
import pe.inkasberries.trazabilidad.model.Usuario;
import pe.inkasberries.trazabilidad.model.dto.UsuarioSesion;
import pe.inkasberries.trazabilidad.security.LimitadorIntentos;
import pe.inkasberries.trazabilidad.security.PasswordHasher;
import pe.inkasberries.trazabilidad.service.AuditoriaService;
import pe.inkasberries.trazabilidad.service.AutenticacionService;

import java.util.Optional;
import java.util.UUID;

/**
 * Implementación de {@link AutenticacionService}.
 *
 * <p>Medidas de seguridad aplicadas:</p>
 * <ul>
 *   <li>Contraseñas verificadas contra hash BCrypt (nunca texto plano).</li>
 *   <li>Mensaje de error genérico: no revela si el correo existe.</li>
 *   <li>Si el usuario no existe igual se calcula un hash, para que el tiempo de
 *       respuesta no delate cuentas válidas.</li>
 *   <li>Bloqueo temporal tras varios intentos fallidos (fuerza bruta).</li>
 *   <li>Auditoría de inicios de sesión exitosos y fallidos.</li>
 * </ul>
 */
public class AutenticacionServiceImpl implements AutenticacionService {

    private static final Logger LOG = LoggerFactory.getLogger(AutenticacionServiceImpl.class);

    static final String MENSAJE_CREDENCIALES = "Usuario o contraseña incorrectos.";
    static final String MENSAJE_BLOQUEO =
            "Demasiados intentos fallidos. Por seguridad, espere unos minutos antes de volver a intentar.";
    private static final int LARGO_MAX_CORREO = 120;
    private static final int LARGO_MAX_PASSWORD = 72; // límite de BCrypt

    private final IUsuarioDAO usuarioDAO;
    private final PasswordHasher hasher;
    private final LimitadorIntentos limitador;
    private final AuditoriaService auditoria;
    private final String hashFicticio;

    public AutenticacionServiceImpl(IUsuarioDAO usuarioDAO, PasswordHasher hasher,
                                    LimitadorIntentos limitador, AuditoriaService auditoria) {
        this.usuarioDAO = usuarioDAO;
        this.hasher = hasher;
        this.limitador = limitador;
        this.auditoria = auditoria;
        this.hashFicticio = hasher.hash(UUID.randomUUID().toString());
    }

    @Override
    public UsuarioSesion autenticar(String correo, String password, String ip) {
        String correoNormalizado = StringUtils.lowerCase(StringUtils.trimToEmpty(correo));
        if (correoNormalizado.isEmpty() || StringUtils.isEmpty(password)) {
            throw new ValidacionException("Ingrese su usuario y contraseña.");
        }
        if (correoNormalizado.length() > LARGO_MAX_CORREO || password.length() > LARGO_MAX_PASSWORD) {
            throw new AutenticacionException(MENSAJE_CREDENCIALES);
        }

        if (limitador.estaBloqueado(correoNormalizado)) {
            LOG.warn("Intento de acceso a cuenta bloqueada temporalmente desde {}", ip);
            auditoria.registrar(null, Accion.LOGIN_FALLIDO, "usuario", null,
                    "Cuenta bloqueada temporalmente: " + correoNormalizado, ip);
            throw new AutenticacionException(MENSAJE_BLOQUEO);
        }

        Optional<Usuario> encontrado = usuarioDAO.buscarPorCorreo(correoNormalizado);
        String hash = encontrado.map(Usuario::getPasswordHash).orElse(hashFicticio);
        boolean passwordCorrecta = hasher.verificar(password, hash);

        if (encontrado.isEmpty() || !passwordCorrecta || !encontrado.get().isActivo()) {
            limitador.registrarFallo(correoNormalizado);
            Integer idUsuario = encontrado.map(Usuario::getId).orElse(null);
            LOG.info("Inicio de sesión fallido desde {}", ip);
            auditoria.registrar(idUsuario, Accion.LOGIN_FALLIDO, "usuario", idUsuario,
                    "Intento fallido para " + correoNormalizado, ip);
            throw new AutenticacionException(MENSAJE_CREDENCIALES);
        }

        Usuario usuario = encontrado.get();
        limitador.reiniciar(correoNormalizado);
        usuarioDAO.registrarAcceso(usuario.getId());
        auditoria.registrar(usuario.getId(), Accion.LOGIN, "usuario", usuario.getId(), "Inicio de sesión", ip);
        LOG.info("Inicio de sesión exitoso: usuario {} ({})", usuario.getId(), usuario.getRol());
        return UsuarioSesion.desde(usuario);
    }

    @Override
    public void registrarSalida(UsuarioSesion usuario, String ip) {
        if (usuario != null) {
            auditoria.registrar(usuario.getId(), Accion.LOGOUT, "usuario", usuario.getId(), "Cierre de sesión", ip);
        }
    }
}
