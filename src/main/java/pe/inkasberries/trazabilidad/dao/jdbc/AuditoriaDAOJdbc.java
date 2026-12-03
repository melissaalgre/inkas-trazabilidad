package pe.inkasberries.trazabilidad.dao.jdbc;

import pe.inkasberries.trazabilidad.config.ProveedorConexion;
import pe.inkasberries.trazabilidad.dao.IAuditoriaDAO;
import pe.inkasberries.trazabilidad.model.Auditoria;

import java.sql.Timestamp;
import java.sql.Types;
import java.util.List;

/** Implementación MySQL de {@link IAuditoriaDAO}. */
public class AuditoriaDAOJdbc extends JdbcDaoBase implements IAuditoriaDAO {

    public AuditoriaDAOJdbc(ProveedorConexion proveedor) {
        super(proveedor);
    }

    @Override
    public void registrar(Auditoria a) {
        String sql = "INSERT INTO auditoria (id_usuario, fecha_hora, accion, entidad, registro_id, detalle, ip) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        actualizar(sql, ps -> {
            if (a.getIdUsuario() == null) {
                ps.setNull(1, Types.INTEGER);
            } else {
                ps.setInt(1, a.getIdUsuario());
            }
            ps.setTimestamp(2, Timestamp.valueOf(a.getFechaHora()));
            ps.setString(3, a.getAccion().name());
            ps.setString(4, a.getEntidad());
            if (a.getRegistroId() == null) {
                ps.setNull(5, Types.INTEGER);
            } else {
                ps.setInt(5, a.getRegistroId());
            }
            ps.setString(6, a.getDetalle());
            ps.setString(7, a.getIp());
        });
    }

    @Override
    public List<Auditoria> listarRecientes(int limite) {
        String sql = "SELECT a.id_auditoria, a.id_usuario, u.nombre AS usuario, a.fecha_hora, a.accion, "
                + "a.entidad, a.registro_id, a.detalle, a.ip "
                + "FROM auditoria a LEFT JOIN usuario u ON u.id_usuario = a.id_usuario "
                + "ORDER BY a.fecha_hora DESC, a.id_auditoria DESC LIMIT ?";
        return listar(sql, ps -> ps.setInt(1, limite), rs -> {
            Auditoria a = new Auditoria();
            a.setId(rs.getInt("id_auditoria"));
            a.setIdUsuario(enteroNulo(rs, "id_usuario"));
            a.setNombreUsuario(rs.getString("usuario"));
            a.setFechaHora(fechaHora(rs, "fecha_hora"));
            a.setAccion(Auditoria.Accion.valueOf(rs.getString("accion")));
            a.setEntidad(rs.getString("entidad"));
            a.setRegistroId(enteroNulo(rs, "registro_id"));
            a.setDetalle(rs.getString("detalle"));
            a.setIp(rs.getString("ip"));
            return a;
        });
    }

    @Override
    public int contarDesde(Auditoria.Accion accion, java.time.LocalDateTime desde) {
        return buscarUno("SELECT COUNT(*) AS total FROM auditoria WHERE accion = ? AND fecha_hora >= ?", ps -> {
            ps.setString(1, accion.name());
            ps.setTimestamp(2, Timestamp.valueOf(desde));
        }, rs -> rs.getInt("total")).orElse(0);
    }
}
