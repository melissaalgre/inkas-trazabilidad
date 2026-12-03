package pe.inkasberries.trazabilidad.dao.jdbc;

import pe.inkasberries.trazabilidad.config.ProveedorConexion;
import pe.inkasberries.trazabilidad.dao.IRecepcionDAO;
import pe.inkasberries.trazabilidad.model.CondicionRecepcion;
import pe.inkasberries.trazabilidad.model.Recepcion;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

/** Implementación MySQL de {@link IRecepcionDAO}. */
public class RecepcionDAOJdbc extends JdbcDaoBase implements IRecepcionDAO {

    private static final String SELECT =
            "SELECT r.id_recepcion, r.id_lote, l.codigo, r.id_usuario, u.nombre AS responsable, r.fecha_hora, "
                    + "r.kg_recibidos, r.condicion, r.observaciones FROM recepcion r "
                    + "JOIN lote l ON l.id_lote = r.id_lote JOIN usuario u ON u.id_usuario = r.id_usuario ";

    public RecepcionDAOJdbc(ProveedorConexion proveedor) {
        super(proveedor);
    }

    @Override
    public int insertar(Recepcion r) {
        return insertarYObtenerId("INSERT INTO recepcion (id_lote, id_usuario, fecha_hora, kg_recibidos, condicion, "
                + "observaciones) VALUES (?, ?, ?, ?, ?, ?)", ps -> {
            ps.setInt(1, r.getIdLote());
            ps.setInt(2, r.getIdUsuario());
            ps.setTimestamp(3, Timestamp.valueOf(r.getFechaHora()));
            ps.setBigDecimal(4, r.getKgRecibidos());
            ps.setString(5, r.getCondicion().name());
            ps.setString(6, r.getObservaciones());
        });
    }

    @Override
    public List<Recepcion> listarPorLote(int idLote) {
        return listar(SELECT + "WHERE r.id_lote = ? ORDER BY r.fecha_hora", ps -> ps.setInt(1, idLote), RecepcionDAOJdbc::mapear);
    }

    @Override
    public List<Recepcion> listarRecientes(int limite) {
        return listar(SELECT + "ORDER BY r.fecha_hora DESC, r.id_recepcion DESC LIMIT ?", ps -> ps.setInt(1, limite),
                RecepcionDAOJdbc::mapear);
    }

    @Override
    public BigDecimal totalKgPorLote(int idLote) {
        return buscarUno("SELECT COALESCE(SUM(kg_recibidos), 0) AS kg FROM recepcion WHERE id_lote = ?",
                ps -> ps.setInt(1, idLote), rs -> decimal(rs, "kg")).orElse(BigDecimal.ZERO);
    }

    private static Recepcion mapear(ResultSet rs) throws SQLException {
        Recepcion r = new Recepcion();
        r.setId(rs.getInt("id_recepcion"));
        r.setIdLote(rs.getInt("id_lote"));
        r.setCodigoLote(rs.getString("codigo"));
        r.setIdUsuario(rs.getInt("id_usuario"));
        r.setResponsable(rs.getString("responsable"));
        r.setFechaHora(fechaHora(rs, "fecha_hora"));
        r.setKgRecibidos(decimal(rs, "kg_recibidos"));
        r.setCondicion(CondicionRecepcion.valueOf(rs.getString("condicion")));
        r.setObservaciones(rs.getString("observaciones"));
        return r;
    }
}
