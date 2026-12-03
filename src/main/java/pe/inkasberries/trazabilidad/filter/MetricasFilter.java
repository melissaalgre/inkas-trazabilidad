package pe.inkasberries.trazabilidad.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import pe.inkasberries.trazabilidad.config.AppContext;
import pe.inkasberries.trazabilidad.model.dto.UsuarioSesion;
import pe.inkasberries.trazabilidad.monitoreo.MetricasAplicacion;

import java.io.IOException;
import java.util.UUID;

/**
 * Primer filtro de la cadena. Para cada petición:
 * <ul>
 *   <li>Agrega al log (MDC) un id de petición, el usuario y la IP: logs estructurados.</li>
 *   <li>Mide el tiempo de respuesta y lo registra en {@link MetricasAplicacion}.</li>
 *   <li>Registra un WARN si la petición es lenta y un ERROR si termina en 5xx.</li>
 * </ul>
 */
public class MetricasFilter extends HttpFilter {

    private static final long serialVersionUID = 1L;
    private static final Logger LOG = LoggerFactory.getLogger(MetricasFilter.class);

    /** Módulos conocidos; cualquier otra ruta se agrupa en "/otros" para no crecer sin límite. */
    private static final java.util.Set<String> MODULOS = java.util.Set.of("/", "/login", "/logout", "/recuperar",
            "/dashboard", "/lotes", "/cosecha", "/recepcion", "/calidad", "/packing", "/trazabilidad",
            "/auditoria", "/monitoreo", "/health");

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        String ruta = req.getRequestURI().substring(req.getContextPath().length());
        if (ruta.startsWith("/assets/")) {
            chain.doFilter(req, resp);
            return;
        }
        MDC.put("requestId", UUID.randomUUID().toString().substring(0, 8));
        MDC.put("ip", req.getRemoteAddr());
        HttpSession sesion = req.getSession(false);
        if (sesion != null && sesion.getAttribute(AutenticacionFilter.USUARIO_SESION) instanceof UsuarioSesion u) {
            MDC.put("usuario", u.getCorreo());
        }
        long inicio = System.nanoTime();
        try {
            chain.doFilter(req, resp);
        } finally {
            long ms = (System.nanoTime() - inicio) / 1_000_000;
            int estado = resp.getStatus();
            MetricasAplicacion metricas = metricas(req);
            if (metricas != null) {
                metricas.registrar(modulo(ruta), ms, estado);
            }
            if (ms >= MetricasAplicacion.UMBRAL_LENTA_MS) {
                LOG.warn("Petición lenta: {} {} tardó {} ms", req.getMethod(), ruta, ms);
            }
            if (estado >= 500) {
                LOG.error("Respuesta con error {}: {} {}", estado, req.getMethod(), ruta);
            }
            MDC.clear();
        }
    }

    /** @return primer segmento de la ruta, ej. "/lotes/detalle" → "/lotes" */
    public static String modulo(String ruta) {
        if (ruta == null || ruta.isEmpty() || "/".equals(ruta)) {
            return "/";
        }
        int fin = ruta.indexOf('/', 1);
        String modulo = fin < 0 ? ruta : ruta.substring(0, fin);
        return MODULOS.contains(modulo) ? modulo : "/otros";
    }

    private MetricasAplicacion metricas(HttpServletRequest req) {
        Object ctx = req.getServletContext().getAttribute(AppContext.ATRIBUTO);
        return ctx instanceof AppContext app ? app.getMetricas() : null;
    }
}
