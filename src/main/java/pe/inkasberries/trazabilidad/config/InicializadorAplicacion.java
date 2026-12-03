package pe.inkasberries.trazabilidad.config;

import com.zaxxer.hikari.HikariDataSource;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Clock;
import java.time.ZoneId;

/** Arranca y detiene la aplicación: crea el pool de conexiones y el {@link AppContext}. */
@WebListener
public class InicializadorAplicacion implements ServletContextListener {

    private static final Logger LOG = LoggerFactory.getLogger(InicializadorAplicacion.class);
    public static final ZoneId ZONA = ZoneId.of("America/Lima");

    private HikariDataSource dataSource;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try {
            dataSource = ConfiguracionBD.crearDataSource();
            sce.getServletContext().setAttribute(AppContext.ATRIBUTO, AppContext.crear(dataSource, Clock.system(ZONA)));
            LOG.info("Sistema de Trazabilidad Inka's Berries iniciado");
        } catch (RuntimeException e) {
            LOG.error("No se pudo iniciar la aplicación. Verifique que MySQL esté en ejecución y que "
                    + "db.properties tenga la URL, usuario y contraseña correctos.", e);
            throw e;
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        if (dataSource != null) {
            dataSource.close();
            LOG.info("Pool de conexiones cerrado");
        }
    }
}
