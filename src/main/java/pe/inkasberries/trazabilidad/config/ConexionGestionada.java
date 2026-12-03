package pe.inkasberries.trazabilidad.config;

import java.sql.Connection;
import java.sql.SQLException;


public final class ConexionGestionada implements AutoCloseable {

    private final Connection conexion;
    private final boolean propia;

    ConexionGestionada(Connection conexion, boolean propia) {
        this.conexion = conexion;
        this.propia = propia;
    }

    public Connection get() {
        return conexion;
    }

    @Override
    public void close() throws SQLException {
        if (propia) {
            conexion.close();
        }
    }
}
