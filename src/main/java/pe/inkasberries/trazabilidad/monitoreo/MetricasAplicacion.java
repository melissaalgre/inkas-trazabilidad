package pe.inkasberries.trazabilidad.monitoreo;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAdder;

/**
 * Métricas de rendimiento en memoria (thread-safe): peticiones, tiempos de
 * respuesta, errores y peticiones lentas, en total y por módulo.
 * Las alimenta {@link pe.inkasberries.trazabilidad.filter.MetricasFilter}.
 */
public class MetricasAplicacion {

    /** Umbral a partir del cual una petición se considera lenta. */
    public static final long UMBRAL_LENTA_MS = 2000;

    private final Clock reloj;
    private final Instant inicio;
    private final Contador total = new Contador();
    private final Map<String, Contador> porModulo = new ConcurrentHashMap<>();

    public MetricasAplicacion(Clock reloj) {
        this.reloj = reloj;
        this.inicio = reloj.instant();
    }

    /**
     * Registra una petición atendida.
     *
     * @param modulo   primer segmento de la ruta, ej. "/lotes"
     * @param duracion tiempo de respuesta en milisegundos
     * @param estado   código HTTP de la respuesta
     */
    public void registrar(String modulo, long duracion, int estado) {
        total.registrar(duracion, estado);
        porModulo.computeIfAbsent(modulo, k -> new Contador()).registrar(duracion, estado);
    }

    public Duration getTiempoActivo() {
        return Duration.between(inicio, reloj.instant());
    }

    public Contador getTotal() {
        return total;
    }

    /** @return contadores por módulo, ordenados alfabéticamente */
    public Map<String, Contador> getPorModulo() {
        return new TreeMap<>(porModulo);
    }

    /** Acumuladores de un conjunto de peticiones. */
    public static final class Contador {
        private final LongAdder peticiones = new LongAdder();
        private final LongAdder errores = new LongAdder();
        private final LongAdder errores4xx = new LongAdder();
        private final LongAdder lentas = new LongAdder();
        private final LongAdder tiempoTotal = new LongAdder();
        private final AtomicLong tiempoMaximo = new AtomicLong();

        void registrar(long duracion, int estado) {
            peticiones.increment();
            tiempoTotal.add(duracion);
            tiempoMaximo.accumulateAndGet(duracion, Math::max);
            if (estado >= 500) {
                errores.increment();
            } else if (estado >= 400) {
                errores4xx.increment();
            }
            if (duracion >= UMBRAL_LENTA_MS) {
                lentas.increment();
            }
        }

        public long getPeticiones() { return peticiones.sum(); }

        /** @return respuestas 5xx (errores del servidor) */
        public long getErrores() { return errores.sum(); }

        /** @return respuestas 4xx (accesos denegados, páginas inexistentes) */
        public long getErrores4xx() { return errores4xx.sum(); }

        public long getLentas() { return lentas.sum(); }

        public long getTiempoMaximo() { return tiempoMaximo.get(); }

        /** @return tiempo de respuesta promedio en ms */
        public long getTiempoPromedio() {
            long n = peticiones.sum();
            return n == 0 ? 0 : tiempoTotal.sum() / n;
        }
    }
}
