package pe.inkasberries.trazabilidad.monitoreo;

import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/** Health check de MySQL: ejecuta {@code SELECT 1}, mide la latencia y lee las métricas de HikariCP. */
public class SaludBaseDatosHikari implements SaludBaseDatos {

    private static final Logger LOG = LoggerFactory.getLogger(SaludBaseDatosHikari.class);

    private final DataSource dataSource;

    public SaludBaseDatosHikari(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void verificar(EstadoSalud destino) {
        long inicio = System.nanoTime();
        try (Connection c = dataSource.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT 1")) {
            ps.executeQuery().close();
            destino.setBaseDatosArriba(true);
        } catch (SQLException e) {
            destino.setBaseDatosArriba(false);
            LOG.error("Health check: la base de datos no responde (SQLState {})", e.getSQLState());
        }
        destino.setLatenciaBaseDatosMs((System.nanoTime() - inicio) / 1_000_000);

        if (dataSource instanceof HikariDataSource hikari) {
            destino.setConexionesMaximas(hikari.getMaximumPoolSize());
            HikariPoolMXBean pool = hikari.getHikariPoolMXBean();
            if (pool != null) {
                destino.setConexionesActivas(pool.getActiveConnections());
                destino.setConexionesInactivas(pool.getIdleConnections());
                destino.setConexionesTotales(pool.getTotalConnections());
                destino.setHilosEsperando(pool.getThreadsAwaitingConnection());
            }
        }
    }
}
