package pe.inkasberries.trazabilidad.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Agrega cabeceras HTTP de seguridad a todas las respuestas:
 * <ul>
 *   <li>CSP: la interfaz no ejecuta ningún script (script-src 'none').</li>
 *   <li>X-Frame-Options: evita clickjacking.</li>
 *   <li>X-Content-Type-Options: evita que el navegador "adivine" tipos.</li>
 *   <li>Cache-Control: las páginas con datos no se guardan en caché.</li>
 * </ul>
 */
public class CabecerasSeguridadFilter extends HttpFilter {

    private static final long serialVersionUID = 1L;

    private static final String CSP = "default-src 'self'; script-src 'none'; object-src 'none'; "
            + "style-src 'self' 'unsafe-inline' https://fonts.googleapis.com; "
            + "font-src 'self' https://fonts.gstatic.com; img-src 'self' data:; "
            + "form-action 'self'; frame-ancestors 'none'; base-uri 'self'";

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        resp.setHeader("Content-Security-Policy", CSP);
        resp.setHeader("X-Frame-Options", "DENY");
        resp.setHeader("X-Content-Type-Options", "nosniff");
        resp.setHeader("Referrer-Policy", "same-origin");
        if (!req.getRequestURI().startsWith(req.getContextPath() + "/assets/")) {
            resp.setHeader("Cache-Control", "no-store");
        }
        chain.doFilter(req, resp);
    }
}
