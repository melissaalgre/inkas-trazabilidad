package pe.inkasberries.trazabilidad.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import pe.inkasberries.trazabilidad.model.dto.UsuarioSesion;
import pe.inkasberries.trazabilidad.security.Permiso;
import pe.inkasberries.trazabilidad.security.PoliticaAcceso;

import java.io.IOException;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Protege todas las rutas: si no hay usuario en sesión, redirige al login.
 * Además publica el usuario y sus permisos para que las vistas muestren
 * solo las opciones permitidas.
 */
public class AutenticacionFilter extends HttpFilter {

    private static final long serialVersionUID = 1L;

    public static final String USUARIO_SESION = "usuario";

    private static final Set<String> RUTAS_PUBLICAS = Set.of("/login", "/recuperar", "/health");

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        String ruta = req.getRequestURI().substring(req.getContextPath().length());
        if (RUTAS_PUBLICAS.contains(ruta) || ruta.startsWith("/assets/")) {
            chain.doFilter(req, resp);
            return;
        }

        HttpSession sesion = req.getSession(false);
        UsuarioSesion usuario = sesion == null ? null : (UsuarioSesion) sesion.getAttribute(USUARIO_SESION);
        if (usuario == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        Set<String> permisos = PoliticaAcceso.permisosDe(usuario.getRol()).stream()
                .map(Permiso::name).collect(Collectors.toUnmodifiableSet());
        req.setAttribute("usuarioActual", usuario);
        req.setAttribute("permisos", permisos);
        chain.doFilter(req, resp);
    }
}
