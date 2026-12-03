package pe.inkasberries.trazabilidad.dao.jdbc;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pe.inkasberries.trazabilidad.config.ConexionGestionada;
import pe.inkasberries.trazabilidad.config.ProveedorConexion;
import pe.inkasberries.trazabilidad.exception.CodigoDuplicadoException;
import pe.inkasberries.trazabilidad.exception.PersistenciaException;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Clase base de los DAO JDBC. Centraliza el manejo de recursos y errores
 * para que cada DAO solo declare su SQL y su mapeo.
 *
 * <p>Seguridad (RNF-04): TODAS las consultas usan {@link PreparedStatement}
 * con parámetros; nunca se concatenan valores ingresados por el usuario, lo
 * que previene la inyección SQL.</p>
 */
abstract class JdbcDaoBase {

    private static final int MYSQL_DUPLICATE_KEY = 1062;

    protected final Logger log = LoggerFactory.getLogger(getClass());
    private final ProveedorConexion proveedor;

    protected JdbcDaoBase(ProveedorConexion proveedor) {
        this.proveedor = proveedor;
    }

    /** Asigna los parámetros de una sentencia preparada. */
    @FunctionalInterface
    protected interface Parametros {
        void aplicar(PreparedStatement ps) throws SQLException;
    }

    /** Convierte una fila del ResultSet en un objeto. */
    @FunctionalInterface
    protected interface Mapeador<T> {
        T mapear(ResultSet rs) throws SQLException;
    }

    protected static final Parametros SIN_PARAMETROS = ps -> { };

    protected <T> List<T> listar(String sql, Parametros parametros, Mapeador<T> mapeador) {
        try (ConexionGestionada c = proveedor.obtener();
             PreparedStatement ps = c.get().prepareStatement(sql)) {
            parametros.aplicar(ps);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(mapeador.mapear(rs));
                }
                return lista;
            }
        } catch (SQLException e) {
            throw traducir("consulta", e);
        }
    }

    protected <T> Optional<T> buscarUno(String sql, Parametros parametros, Mapeador<T> mapeador) {
        List<T> resultado = listar(sql, parametros, mapeador);
        return resultado.isEmpty() ? Optional.empty() : Optional.of(resultado.get(0));
    }

    protected int actualizar(String sql, Parametros parametros) {
        try (ConexionGestionada c = proveedor.obtener();
             PreparedStatement ps = c.get().prepareStatement(sql)) {
            parametros.aplicar(ps);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw traducir("actualización", e);
        }
    }

    protected int insertarYObtenerId(String sql, Parametros parametros) {
        try (ConexionGestionada c = proveedor.obtener();
             PreparedStatement ps = c.get().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            parametros.aplicar(ps);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                throw new SQLException("No se generó la clave primaria");
            }
        } catch (SQLException e) {
            throw traducir("inserción", e);
        }
    }

    /** El detalle técnico se registra en el log; la excepción no expone SQL al usuario (RNF-07). */
    private PersistenciaException traducir(String operacion, SQLException e) {
        if (e.getErrorCode() == MYSQL_DUPLICATE_KEY) {
            log.warn("Registro duplicado en {}: {}", operacion, e.getMessage());
            return new CodigoDuplicadoException("Registro duplicado", e);
        }
        log.error("Error de base de datos en {} (SQLState {})", operacion, e.getSQLState(), e);
        return new PersistenciaException("Error de acceso a datos en " + operacion, e);
    }

    // ------------------------------------------------------------ utilidades

    protected static LocalDate fecha(ResultSet rs, String columna) throws SQLException {
        Date d = rs.getDate(columna);
        return d == null ? null : d.toLocalDate();
    }

    protected static LocalDateTime fechaHora(ResultSet rs, String columna) throws SQLException {
        Timestamp t = rs.getTimestamp(columna);
        return t == null ? null : t.toLocalDateTime();
    }

    protected static BigDecimal decimal(ResultSet rs, String columna) throws SQLException {
        BigDecimal v = rs.getBigDecimal(columna);
        return v == null ? BigDecimal.ZERO : v;
    }

    protected static Integer enteroNulo(ResultSet rs, String columna) throws SQLException {
        int v = rs.getInt(columna);
        return rs.wasNull() ? null : v;
    }

    /** Escapa comodines de LIKE para que el texto del usuario se busque literalmente. */
    protected static String patronLike(String texto) {
        String escapado = texto.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        return "%" + escapado + "%";
    }
}
