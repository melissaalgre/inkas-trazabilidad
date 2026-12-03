package pe.inkasberries.trazabilidad.security;

import com.google.common.base.Ticker;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Implementación con caché de Google Guava: cuenta los fallos por correo y
 * los olvida automáticamente pasado el tiempo de bloqueo.
 */
public class LimitadorIntentosGuava implements LimitadorIntentos {

    private final int maxIntentos;
    private final LoadingCache<String, AtomicInteger> fallos;

    public LimitadorIntentosGuava(int maxIntentos, Duration bloqueo) {
        this(maxIntentos, bloqueo, Ticker.systemTicker());
    }

    /** Constructor que permite inyectar el reloj (útil en pruebas). */
    public LimitadorIntentosGuava(int maxIntentos, Duration bloqueo, Ticker ticker) {
        this.maxIntentos = maxIntentos;
        this.fallos = CacheBuilder.newBuilder()
                .expireAfterWrite(bloqueo)
                .maximumSize(10_000)
                .ticker(ticker)
                .build(CacheLoader.from(() -> new AtomicInteger(0)));
    }

    @Override
    public boolean estaBloqueado(String clave) {
        AtomicInteger contador = fallos.getIfPresent(normalizar(clave));
        return contador != null && contador.get() >= maxIntentos;
    }

    @Override
    public void registrarFallo(String clave) {
        String k = normalizar(clave);
        int actual = fallos.getUnchecked(k).incrementAndGet();
        // Se reinserta para renovar el tiempo de expiración desde el último fallo.
        fallos.put(k, new AtomicInteger(actual));
    }

    @Override
    public void reiniciar(String clave) {
        fallos.invalidate(normalizar(clave));
    }

    private static String normalizar(String clave) {
        return clave == null ? "" : clave.trim().toLowerCase();
    }
}
