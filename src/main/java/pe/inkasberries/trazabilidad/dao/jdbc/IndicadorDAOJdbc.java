package pe.inkasberries.trazabilidad.dao.jdbc;

import pe.inkasberries.trazabilidad.config.ProveedorConexion;
import pe.inkasberries.trazabilidad.dao.IIndicadorDAO;
import pe.inkasberries.trazabilidad.model.EstadoLote;
import pe.inkasberries.trazabilidad.model.dto.TotalesEtapa;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.Map;

/** Implementación MySQL de {@link IIndicadorDAO}. */
public class IndicadorDAOJdbc extends JdbcDaoBase implements IIndicadorDAO {

    public IndicadorDAOJdbc(ProveedorConexion proveedor) {
        super(proveedor);
    }

    @Override
    public Map<EstadoLote, Integer> contarLotesPorEstado() {
        Map<EstadoLote, Integer> conteo = new EnumMap<>(EstadoLote.class);
        listar("SELECT estado, COUNT(*) AS cantidad FROM lote GROUP BY estado", SIN_PARAMETROS, rs -> {
            conteo.put(EstadoLote.valueOf(rs.getString("estado")), rs.getInt("cantidad"));
            return null;
        });
        return conteo;
    }

    @Override
    public BigDecimal kgCosechadosEn(LocalDate fecha) {
        return sumaPorFecha("SELECT COALESCE(SUM(kg_cosechados), 0) AS kg FROM cosecha WHERE fecha = ?", fecha);
    }

    @Override
    public BigDecimal kgEmpacadosEn(LocalDate fecha) {
        return sumaPorFecha("SELECT COALESCE(SUM(kg_empacados), 0) AS kg FROM packing WHERE fecha = ?", fecha);
    }

    @Override
    public TotalesEtapa totalesPorEtapa() {
        String sql = "SELECT "
                + "(SELECT COALESCE(SUM(kg_cosechados), 0) FROM cosecha) AS cosechados, "
                + "(SELECT COALESCE(SUM(kg_recibidos), 0) FROM recepcion) AS recibidos, "
                + "(SELECT COALESCE(SUM(kg_aprobados), 0) FROM control_calidad) AS aprobados, "
                + "(SELECT COALESCE(SUM(kg_empacados), 0) FROM packing) AS empacados";
        return buscarUno(sql, SIN_PARAMETROS, rs -> new TotalesEtapa(
                decimal(rs, "cosechados"), decimal(rs, "recibidos"),
                decimal(rs, "aprobados"), decimal(rs, "empacados")))
                .orElse(new TotalesEtapa(null, null, null, null));
    }

    @Override
    public int contarLotesEnCosechaDesde(LocalDate limite) {
        String sql = "SELECT COUNT(*) AS total FROM lote l WHERE l.estado = 'EN_COSECHA' "
                + "AND (SELECT MIN(c.fecha) FROM cosecha c WHERE c.id_lote = l.id_lote) <= ?";
        return buscarUno(sql, ps -> ps.setDate(1, Date.valueOf(limite)), rs -> rs.getInt("total")).orElse(0);
    }

    private BigDecimal sumaPorFecha(String sql, LocalDate fecha) {
        return buscarUno(sql, ps -> ps.setDate(1, Date.valueOf(fecha)), rs -> decimal(rs, "kg"))
                .orElse(BigDecimal.ZERO);
    }
}
