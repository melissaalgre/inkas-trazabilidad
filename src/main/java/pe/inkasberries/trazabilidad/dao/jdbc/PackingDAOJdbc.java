package pe.inkasberries.trazabilidad.dao.jdbc;

import pe.inkasberries.trazabilidad.config.ProveedorConexion;
import pe.inkasberries.trazabilidad.dao.IPackingDAO;
import pe.inkasberries.trazabilidad.model.Packing;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/** Implementación MySQL de {@link IPackingDAO}. */
public class PackingDAOJdbc extends JdbcDaoBase implements IPackingDAO {

    private static final String SELECT =
            "SELECT p.id_packing, p.id_lote, l.codigo, p.id_usuario, u.nombre AS responsable, p.fecha, "
                    + "p.kg_procesados, p.kg_empacados, p.presentacion, p.observaciones FROM packing p "
                    + "JOIN lote l ON l.id_lote = p.id_lote JOIN usuario u ON u.id_usuario = p.id_usuario ";

    public PackingDAOJdbc(ProveedorConexion proveedor) {
        super(proveedor);
    }

    @Override
    public int insertar(Packing p) {
        return insertarYObtenerId("INSERT INTO packing (id_lote, id_usuario, fecha, kg_procesados, kg_empacados, "
                + "presentacion, observaciones) VALUES (?, ?, ?, ?, ?, ?, ?)", ps -> {
            ps.setInt(1, p.getIdLote());
            ps.setInt(2, p.getIdUsuario());
            ps.setDate(3, Date.valueOf(p.getFecha()));
            ps.setBigDecimal(4, p.getKgProcesados());
            ps.setBigDecimal(5, p.getKgEmpacados());
            ps.setString(6, p.getPresentacion());
            ps.setString(7, p.getObservaciones());
        });
    }

    @Override
    public List<Packing> listarPorLote(int idLote) {
        return listar(SELECT + "WHERE p.id_lote = ? ORDER BY p.fecha, p.id_packing", ps -> ps.setInt(1, idLote),
                PackingDAOJdbc::mapear);
    }

    @Override
    public List<Packing> listarRecientes(int limite) {
        return listar(SELECT + "ORDER BY p.fecha DESC, p.id_packing DESC LIMIT ?", ps -> ps.setInt(1, limite),
                PackingDAOJdbc::mapear);
    }

    private static Packing mapear(ResultSet rs) throws SQLException {
        Packing p = new Packing();
        p.setId(rs.getInt("id_packing"));
        p.setIdLote(rs.getInt("id_lote"));
        p.setCodigoLote(rs.getString("codigo"));
        p.setIdUsuario(rs.getInt("id_usuario"));
        p.setResponsable(rs.getString("responsable"));
        p.setFecha(fecha(rs, "fecha"));
        p.setKgProcesados(decimal(rs, "kg_procesados"));
        p.setKgEmpacados(decimal(rs, "kg_empacados"));
        p.setPresentacion(rs.getString("presentacion"));
        p.setObservaciones(rs.getString("observaciones"));
        return p;
    }
}
