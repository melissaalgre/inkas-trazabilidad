package pe.inkasberries.trazabilidad.dao.jdbc;

import pe.inkasberries.trazabilidad.config.ProveedorConexion;
import pe.inkasberries.trazabilidad.dao.IHistorialEstadoDAO;
import pe.inkasberries.trazabilidad.model.EstadoLote;
import pe.inkasberries.trazabilidad.model.HistorialEstado;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.List;

/** Implementación MySQL de {@link IHistorialEstadoDAO}. */
public class HistorialEstadoDAOJdbc extends JdbcDaoBase implements IHistorialEstadoDAO {

    private static final String SELECT =
            "SELECT h.id_historial, h.id_lote, l.codigo, h.id_usuario, u.nombre AS usuario, "
                    + "h.estado_anterior, h.estado_nuevo, h.fecha_hora, h.observacion "
                    + "FROM historial_estado h "
                    + "JOIN lote l ON l.id_lote = h.id_lote "
                    + "JOIN usuario u ON u.id_usuario = h.id_usuario ";

    public HistorialEstadoDAOJdbc(ProveedorConexion proveedor) {
        super(proveedor);
    }

    @Override
    public void registrar(HistorialEstado h) {
        String sql = "INSERT INTO historial_estado (id_lote, id_usuario, estado_anterior, estado_nuevo, "
                + "fecha_hora, observacion) VALUES (?, ?, ?, ?, ?, ?)";
        actualizar(sql, ps -> {
            ps.setInt(1, h.getIdLote());
            ps.setInt(2, h.getIdUsuario());
            if (h.getEstadoAnterior() == null) {
                ps.setNull(3, Types.VARCHAR);
            } else {
                ps.setString(3, h.getEstadoAnterior().name());
            }
            ps.setString(4, h.getEstadoNuevo().name());
            ps.setTimestamp(5, Timestamp.valueOf(h.getFechaHora()));
            ps.setString(6, h.getObservacion());
        });
    }

    @Override
    public List<HistorialEstado> listarPorLote(int idLote) {
        return listar(SELECT + "WHERE h.id_lote = ? ORDER BY h.fecha_hora, h.id_historial",
                ps -> ps.setInt(1, idLote), HistorialEstadoDAOJdbc::mapear);
    }

    @Override
    public List<HistorialEstado> listarRecientes(int limite) {
        return listar(SELECT + "ORDER BY h.fecha_hora DESC, h.id_historial DESC LIMIT ?",
                ps -> ps.setInt(1, limite), HistorialEstadoDAOJdbc::mapear);
    }

    private static HistorialEstado mapear(ResultSet rs) throws SQLException {
        HistorialEstado h = new HistorialEstado();
        h.setId(rs.getInt("id_historial"));
        h.setIdLote(rs.getInt("id_lote"));
        h.setCodigoLote(rs.getString("codigo"));
        h.setIdUsuario(rs.getInt("id_usuario"));
        h.setNombreUsuario(rs.getString("usuario"));
        h.setEstadoAnterior(EstadoLote.desdeTexto(rs.getString("estado_anterior")));
        h.setEstadoNuevo(EstadoLote.valueOf(rs.getString("estado_nuevo")));
        h.setFechaHora(fechaHora(rs, "fecha_hora"));
        h.setObservacion(rs.getString("observacion"));
        return h;
    }
}
