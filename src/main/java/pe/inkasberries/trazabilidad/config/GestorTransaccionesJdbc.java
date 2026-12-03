package pe.inkasberries.trazabilidad.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pe.inkasberries.trazabilidad.exception.PersistenciaException;
import pe.inkasberries.trazabilidad.service.GestorTransacciones;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.function.Supplier;

/** Implementación JDBC del gestor de transacciones (commit / rollback). */
public class GestorTransaccionesJdbc implements GestorTransacciones {

    private static final Logger LOG = LoggerFactory.getLogger(GestorTransaccionesJdbc.class);

    private final ProveedorConexion proveedor;

    public GestorTransaccionesJdbc(ProveedorConexion proveedor) {
        this.proveedor = proveedor;
    }

    @Override
    public <T> T enTransaccion(Supplier<T> operacion) {
        if (proveedor.hayTransaccion()) {
            // Transacción anidada: se une a la existente.
            return operacion.get();
        }
        Connection con = null;
        try {
            con = proveedor.getDataSource().getConnection();
            con.setAutoCommit(false);
            proveedor.vincular(con);
            T resultado = operacion.get();
            con.commit();
            return resultado;
        } catch (SQLException e) {
            revertir(con);
            throw new PersistenciaException("No se pudo completar la transacción", e);
        } catch (RuntimeException e) {
            revertir(con);
            throw e;
        } finally {
            proveedor.desvincular();
            cerrar(con);
        }
    }

    private void revertir(Connection con) {
        if (con == null) {
            return;
        }
        try {
            con.rollback();
            LOG.warn("Transacción revertida");
        } catch (SQLException ex) {
            LOG.error("Error al revertir la transacción", ex);
        }
    }

    private void cerrar(Connection con) {
        if (con == null) {
            return;
        }
        try {
            con.setAutoCommit(true);
            con.close();
        } catch (SQLException ex) {
            LOG.error("Error al cerrar la conexión", ex);
        }
    }
}
