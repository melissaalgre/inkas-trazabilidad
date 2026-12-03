package pe.inkasberries.trazabilidad.service.impl;

import pe.inkasberries.trazabilidad.dao.IAuditoriaDAO;
import pe.inkasberries.trazabilidad.model.Auditoria;
import pe.inkasberries.trazabilidad.monitoreo.EstadoSalud;
import pe.inkasberries.trazabilidad.monitoreo.MetricasAplicacion;
import pe.inkasberries.trazabilidad.monitoreo.SaludBaseDatos;
import pe.inkasberries.trazabilidad.service.MonitoreoService;

import java.lang.management.ManagementFactory;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Reúne métricas de la JVM, del pool de conexiones y de la aplicación, y las
 * compara con los umbrales definidos en el plan de monitoreo.
 */
public class MonitoreoServiceImpl implements MonitoreoService {

    /** Umbrales del plan de monitoreo. */
    static final long UMBRAL_RESPUESTA_MS = 2000;
    static final long UMBRAL_ERRORES = 5;
    static final int UMBRAL_MEMORIA_PCT = 80;
    static final int UMBRAL_LOGIN_FALLIDO_HORA = 10;

    private final MetricasAplicacion metricas;
    private final SaludBaseDatos saludBaseDatos;
    private final IAuditoriaDAO auditoriaDAO;
    private final Clock reloj;

    public MonitoreoServiceImpl(MetricasAplicacion metricas, SaludBaseDatos saludBaseDatos,
                                IAuditoriaDAO auditoriaDAO, Clock reloj) {
        this.metricas = metricas;
        this.saludBaseDatos = saludBaseDatos;
        this.auditoriaDAO = auditoriaDAO;
        this.reloj = reloj;
    }

    @Override
    public EstadoSalud estado() {
        EstadoSalud e = new EstadoSalud();
        saludBaseDatos.verificar(e);

        Runtime rt = Runtime.getRuntime();
        e.setMemoriaUsadaMb((rt.totalMemory() - rt.freeMemory()) / (1024 * 1024));
        e.setMemoriaMaximaMb(rt.maxMemory() / (1024 * 1024));
        e.setProcesadores(rt.availableProcessors());
        e.setHilosJvm(ManagementFactory.getThreadMXBean().getThreadCount());
        e.setTiempoActivo(formatear(metricas.getTiempoActivo()));
        e.setTotales(metricas.getTotal());
        e.setPorModulo(metricas.getPorModulo());
        if (e.isBaseDatosArriba()) {
            e.setLoginsFallidosUltimaHora(auditoriaDAO.contarDesde(Auditoria.Accion.LOGIN_FALLIDO,
                    LocalDateTime.now(reloj).minusHours(1)));
        }

        List<String> alertas = evaluarAlertas(e);
        e.setAlertas(alertas);
        e.setEstado(!e.isBaseDatosArriba() ? EstadoSalud.Estado.DOWN
                : alertas.isEmpty() ? EstadoSalud.Estado.UP : EstadoSalud.Estado.DEGRADADO);
        return e;
    }

    /** Compara las métricas con los umbrales del plan de monitoreo. */
    static List<String> evaluarAlertas(EstadoSalud e) {
        List<String> alertas = new ArrayList<>();
        if (!e.isBaseDatosArriba()) {
            alertas.add("La base de datos no responde.");
        }
        if (e.getTotales() != null && e.getTotales().getTiempoPromedio() > UMBRAL_RESPUESTA_MS) {
            alertas.add("Tiempo de respuesta promedio mayor a " + UMBRAL_RESPUESTA_MS + " ms.");
        }
        if (e.getTotales() != null && e.getTotales().getErrores() > UMBRAL_ERRORES) {
            alertas.add("Más de " + UMBRAL_ERRORES + " errores del servidor (5xx).");
        }
        if (e.getPorcentajeMemoria() > UMBRAL_MEMORIA_PCT) {
            alertas.add("Uso de memoria de la JVM mayor al " + UMBRAL_MEMORIA_PCT + " %.");
        }
        if (e.getLoginsFallidosUltimaHora() > UMBRAL_LOGIN_FALLIDO_HORA) {
            alertas.add("Más de " + UMBRAL_LOGIN_FALLIDO_HORA + " inicios de sesión fallidos en la última hora.");
        }
        if (e.getHilosEsperando() > 0) {
            alertas.add("Hay peticiones esperando una conexión libre del pool.");
        }
        return alertas;
    }

    static String formatear(Duration d) {
        long h = d.toHours();
        long m = d.toMinutesPart();
        return h > 0 ? h + " h " + m + " min" : m + " min " + d.toSecondsPart() + " s";
    }
}
