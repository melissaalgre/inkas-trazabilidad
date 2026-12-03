package pe.inkasberries.trazabilidad.dao.jdbc;

import pe.inkasberries.trazabilidad.config.ProveedorConexion;
import pe.inkasberries.trazabilidad.dao.ICalidadDAO;
import pe.inkasberries.trazabilidad.model.ControlCalidad;
import pe.inkasberries.trazabilidad.model.ResultadoCalidad;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

/** Implementación MySQL de {@link ICalidadDAO}. */
public class CalidadDAOJdbc extends JdbcDaoBase implements ICalidadDAO {

    private static final String SELECT =
            "SELECT c.id_calidad, c.id_lote, l.codigo, c.id_usuario, u.nombre AS responsable, c.fecha_control, "
                    + "c.resultado, c.kg_aprobados, c.kg_observados, c.kg_rechazados, c.porcentaje_calidad, "
                    + "c.observaciones FROM control_calidad c "
                    + "JOIN lote l ON l.id_lote = c.id_lote JOIN usuario u ON u.id_usuario = c.id_usuario ";

    public CalidadDAOJdbc(ProveedorConexion proveedor) {
        super(proveedor);
    }

    @Override
    public int insertar(ControlCalidad c) {
        return insertarYObtenerId("INSERT INTO control_calidad (id_lote, id_usuario, fecha_control, resultado, "
                + "kg_aprobados, kg_observados, kg_rechazados, porcentaje_calidad, observaciones) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)", ps -> {
            ps.setInt(1, c.getIdLote());
            ps.setInt(2, c.getIdUsuario());
            ps.setTimestamp(3, Timestamp.valueOf(c.getFechaControl()));
            ps.setString(4, c.getResultado().name());
            ps.setBigDecimal(5, c.getKgAprobados());
            ps.setBigDecimal(6, c.getKgObservados());
            ps.setBigDecimal(7, c.getKgRechazados());
            ps.setBigDecimal(8, c.getPorcentajeCalidad());
            ps.setString(9, c.getObservaciones());
        });
    }

    @Override
    public List<ControlCalidad> listarPorLote(int idLote) {
        return listar(SELECT + "WHERE c.id_lote = ? ORDER BY c.fecha_control, c.id_calidad", ps -> ps.setInt(1, idLote),
                CalidadDAOJdbc::mapear);
    }

    @Override
    public List<ControlCalidad> listarRecientes(int limite) {
        return listar(SELECT + "ORDER BY c.fecha_control DESC, c.id_calidad DESC LIMIT ?", ps -> ps.setInt(1, limite),
                CalidadDAOJdbc::mapear);
    }

    @Override
    public Optional<ControlCalidad> ultimoPorLote(int idLote) {
        return buscarUno(SELECT + "WHERE c.id_lote = ? ORDER BY c.fecha_control DESC, c.id_calidad DESC LIMIT 1",
                ps -> ps.setInt(1, idLote), CalidadDAOJdbc::mapear);
    }

    private static ControlCalidad mapear(ResultSet rs) throws SQLException {
        ControlCalidad c = new ControlCalidad();
        c.setId(rs.getInt("id_calidad"));
        c.setIdLote(rs.getInt("id_lote"));
        c.setCodigoLote(rs.getString("codigo"));
        c.setIdUsuario(rs.getInt("id_usuario"));
        c.setResponsable(rs.getString("responsable"));
        c.setFechaControl(fechaHora(rs, "fecha_control"));
        c.setResultado(ResultadoCalidad.valueOf(rs.getString("resultado")));
        c.setKgAprobados(decimal(rs, "kg_aprobados"));
        c.setKgObservados(decimal(rs, "kg_observados"));
        c.setKgRechazados(decimal(rs, "kg_rechazados"));
        c.setPorcentajeCalidad(rs.getBigDecimal("porcentaje_calidad"));
        c.setObservaciones(rs.getString("observaciones"));
        return c;
    }
}
