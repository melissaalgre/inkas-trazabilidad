package pe.inkasberries.trazabilidad.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pe.inkasberries.trazabilidad.security.TokenCsrf;

import java.io.IOException;

/**
 * Valida el token anti-CSRF en toda petición POST de un usuario autenticado.
 * Si no coincide, la operación se rechaza con 403.
 */
public class CsrfFilter extends HttpFilter {

    private static final long serialVersionUID = 1L;
    private static final Logger LOG = LoggerFactory.getLogger(CsrfFilter.class);

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        HttpSession sesion = req.getSession(false);
        boolean autenticado = sesion != null && sesion.getAttribute(AutenticacionFilter.USUARIO_SESION) != null;

        if ("POST".equalsIgnoreCase(req.getMethod()) && autenticado) {
            String esperado = (String) sesion.getAttribute(TokenCsrf.ATRIBUTO_SESION);
            String recibido = req.getParameter(TokenCsrf.PARAMETRO);
            if (!TokenCsrf.coincide(esperado, recibido)) {
                LOG.warn("Token CSRF inválido en {} desde {}", req.getRequestURI(), req.getRemoteAddr());
                req.setAttribute("mensajeError", "El formulario expiró o no es válido. Recargue la página e inténtelo de nuevo.");
                resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
                req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, resp);
                return;
            }
        }
        chain.doFilter(req, resp);
    }
}
