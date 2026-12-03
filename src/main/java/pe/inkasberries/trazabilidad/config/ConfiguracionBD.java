package pe.inkasberries.trazabilidad.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;


public final class ConfiguracionBD {

    private static final Logger LOG = LoggerFactory.getLogger(ConfiguracionBD.class);
    private static final String ARCHIVO = "db.properties";
    /** Archivo opcional con credenciales reales; está en .gitignore y NUNCA se sube a GitHub. */
    private static final String ARCHIVO_LOCAL = "db-local.properties";

    private ConfiguracionBD() {
    }

    /** @return pool de conexiones listo para usar */
    public static HikariDataSource crearDataSource() {
        Properties props = cargarPropiedades();

        HikariConfig cfg = new HikariConfig();
        cfg.setJdbcUrl(valor(props, "db.url", "INKAS_DB_URL"));
        cfg.setUsername(valor(props, "db.user", "INKAS_DB_USER"));
        cfg.setPassword(valor(props, "db.password", "INKAS_DB_PASSWORD"));
        String driver = valor(props, "db.driver", "INKAS_DB_DRIVER");
        if (StringUtils.isNotBlank(driver)) {
            cfg.setDriverClassName(driver.trim());
        }
        cfg.setMaximumPoolSize(Integer.parseInt(props.getProperty("db.pool.max", "10")));
        cfg.setPoolName("inkas-pool");

        cfg.addDataSourceProperty("cachePrepStmts", "true");
        cfg.addDataSourceProperty("prepStmtCacheSize", "100");

        LOG.info("Conectando a la base de datos {} con el usuario {}", ocultarUrl(cfg.getJdbcUrl()), cfg.getUsername());
        return new HikariDataSource(cfg);
    }

    private static Properties cargarPropiedades() {
        Properties props = new Properties();
        try (InputStream in = ConfiguracionBD.class.getClassLoader().getResourceAsStream(ARCHIVO)) {
            if (in == null) {
                throw new IllegalStateException("No se encontró " + ARCHIVO + " en el classpath");
            }
            props.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer " + ARCHIVO, e);
        }
        try (InputStream local = ConfiguracionBD.class.getClassLoader().getResourceAsStream(ARCHIVO_LOCAL)) {
            if (local != null) {
                props.load(local); // sobrescribe solo las claves que define
                LOG.info("Usando credenciales de {}", ARCHIVO_LOCAL);
            }
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer " + ARCHIVO_LOCAL, e);
        }
        return props;
    }

    /** La variable de entorno tiene prioridad sobre el archivo. */
    private static String valor(Properties props, String clave, String variableEntorno) {
        String env = System.getenv(variableEntorno);
        return StringUtils.isNotBlank(env) ? env : StringUtils.defaultString(props.getProperty(clave)).trim();
    }

    private static String ocultarUrl(String url) {
        return StringUtils.substringBefore(url, "?");
    }
}
