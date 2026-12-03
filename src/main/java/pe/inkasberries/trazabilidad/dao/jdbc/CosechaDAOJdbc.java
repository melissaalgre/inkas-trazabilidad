package pe.inkasberries.trazabilidad.dao.jdbc;

import pe.inkasberries.trazabilidad.config.ProveedorConexion;
import pe.inkasberries.trazabilidad.dao.ICosechaDAO;
import pe.inkasberries.trazabilidad.model.Cosecha;
import pe.inkasberries.trazabilidad.model.Turno;
import pe.inkasberries.trazabilidad.model.dto.CosechaDetalle;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

/** Implementación MySQL de {@link ICosechaDAO}. */
public class CosechaDAOJdbc extends JdbcDaoBase implements ICosechaDAO {

    private static final String SELECT_DETALLE =
            "SELECT co.id_cosecha, co.id_lote, l.codigo, v.nombre AS variedad, co.fecha, co.turno, "
                    + "co.kg_cosechados, u.nombre AS responsable, co.observaciones, co.fecha_registro "
                    + "FROM cosecha co "
                    + "JOIN lote l ON l.id_lote = co.id_lote "
                    + "JOIN variedad v ON v.id_variedad = l.id_variedad "
                    + "JOIN usuario u ON u.id_usuario = co.id_usuario ";

    public CosechaDAOJdbc(ProveedorConexion proveedor) {
        super(proveedor);
    }

    @Override
    public int insertar(Cosecha c) {
        String sql = "INSERT INTO cosecha (id_lote, id_usuario, fecha, turno, kg_cosechados, observaciones, "
                + "fecha_registro) VALUES (?, ?, ?, ?, ?, ?, ?)";
        return insertarYObtenerId(sql, ps -> {
            ps.setInt(1, c.getIdLote());
            ps.setInt(2, c.getIdUsuario());
            ps.setDate(3, Date.valueOf(c.getFecha()));
            ps.setString(4, c.getTurno().name());
            ps.setBigDecimal(5, c.getKgCosechados());
            ps.setString(6, c.getObservaciones());
            ps.setTimestamp(7, Timestamp.valueOf(c.getFechaRegistro()));
        });
    }

    @Override
    public List<CosechaDetalle> listarPorLote(int idLote) {
        return listar(SELECT_DETALLE + "WHERE co.id_lote = ? ORDER BY co.fecha, co.fecha_registro",
                ps -> ps.setInt(1, idLote), CosechaDAOJdbc::mapear);
    }

    @Override
    public List<CosechaDetalle> listarRecientes(int limite) {
        return listar(SELECT_DETALLE + "ORDER BY co.fecha_registro DESC, co.id_cosecha DESC LIMIT ?",
                ps -> ps.setInt(1, limite), CosechaDAOJdbc::mapear);
    }

    private static CosechaDetalle mapear(ResultSet rs) throws SQLException {
        CosechaDetalle d = new CosechaDetalle();
        d.setId(rs.getInt("id_cosecha"));
        d.setIdLote(rs.getInt("id_lote"));
        d.setCodigoLote(rs.getString("codigo"));
        d.setVariedad(rs.getString("variedad"));
        d.setFecha(fecha(rs, "fecha"));
        d.setTurno(Turno.valueOf(rs.getString("turno")));
        d.setKgCosechados(decimal(rs, "kg_cosechados"));
        d.setResponsable(rs.getString("responsable"));
        d.setObservaciones(rs.getString("observaciones"));
        d.setFechaRegistro(fechaHora(rs, "fecha_registro"));
        return d;
    }
}
