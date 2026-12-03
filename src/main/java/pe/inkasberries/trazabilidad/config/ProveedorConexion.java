package pe.inkasberries.trazabilidad.config;

import com.google.common.base.Preconditions;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;


public class ProveedorConexion {

    private final DataSource dataSource;
    private final ThreadLocal<Connection> transaccionActual = new ThreadLocal<>();

    public ProveedorConexion(DataSource dataSource) {
        this.dataSource = Preconditions.checkNotNull(dataSource, "dataSource");
    }

    /**
     * @return conexión lista para usar; ciérrala siempre con try-with-resources
     * @throws SQLException si el pool no puede entregar una conexión
     */
    public ConexionGestionada obtener() throws SQLException {
        Connection enCurso = transaccionActual.get();
        if (enCurso != null) {
            return new ConexionGestionada(enCurso, false);
        }
        return new ConexionGestionada(dataSource.getConnection(), true);
    }

    DataSource getDataSource() {
        return dataSource;
    }

    boolean hayTransaccion() {
        return transaccionActual.get() != null;
    }

    void vincular(Connection conexion) {
        transaccionActual.set(conexion);
    }

    void desvincular() {
        transaccionActual.remove();
    }
}
