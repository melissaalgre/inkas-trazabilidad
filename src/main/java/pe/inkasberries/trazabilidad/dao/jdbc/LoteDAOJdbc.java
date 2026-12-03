package pe.inkasberries.trazabilidad.dao.jdbc;

import pe.inkasberries.trazabilidad.config.ProveedorConexion;
import pe.inkasberries.trazabilidad.dao.ILoteDAO;
import pe.inkasberries.trazabilidad.model.EstadoLote;
import pe.inkasberries.trazabilidad.model.Lote;
import pe.inkasberries.trazabilidad.model.dto.FiltroLote;
import pe.inkasberries.trazabilidad.model.dto.LoteResumen;
import pe.inkasberries.trazabilidad.model.dto.Pagina;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/** Implementación MySQL de {@link ILoteDAO}. */
public class LoteDAOJdbc extends JdbcDaoBase implements ILoteDAO {

    private static final String SELECT_RESUMEN =
            "SELECT l.id_lote, l.codigo, l.estado, l.fecha_creacion, l.observaciones, "
                    + "f.id_fundo, f.nombre AS fundo, c.id_campo, c.nombre AS campo, "
                    + "v.id_variedad, v.nombre AS variedad, ca.id_campana, ca.nombre AS campana, "
                    + "u.nombre AS responsable, "
                    + "COALESCE((SELECT SUM(co.kg_cosechados) FROM cosecha co WHERE co.id_lote = l.id_lote), 0) AS kg_cosechados ";

    private static final String FROM_RESUMEN =
            "FROM lote l "
                    + "JOIN campo c ON c.id_campo = l.id_campo "
                    + "JOIN fundo f ON f.id_fundo = c.id_fundo "
                    + "JOIN variedad v ON v.id_variedad = l.id_variedad "
                    + "JOIN campana ca ON ca.id_campana = l.id_campana "
                    + "JOIN usuario u ON u.id_usuario = l.id_responsable ";

    private static final String ORDEN = "ORDER BY l.fecha_creacion DESC, l.id_lote DESC ";

    public LoteDAOJdbc(ProveedorConexion proveedor) {
        super(proveedor);
    }

    @Override
    public int insertar(Lote lote) {
        String sql = "INSERT INTO lote (codigo, id_campo, id_variedad, id_campana, id_responsable, estado, "
                + "fecha_creacion, observaciones) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        return insertarYObtenerId(sql, ps -> {
            ps.setString(1, lote.getCodigo());
            ps.setInt(2, lote.getIdCampo());
            ps.setInt(3, lote.getIdVariedad());
            ps.setInt(4, lote.getIdCampana());
            ps.setInt(5, lote.getIdResponsable());
            ps.setString(6, lote.getEstado().name());
            ps.setTimestamp(7, Timestamp.valueOf(lote.getFechaCreacion()));
            ps.setString(8, lote.getObservaciones());
        });
    }

    @Override
    public void actualizar(Lote lote) {
        String sql = "UPDATE lote SET id_campo = ?, id_variedad = ?, id_campana = ?, observaciones = ? "
                + "WHERE id_lote = ?";
        actualizar(sql, ps -> {
            ps.setInt(1, lote.getIdCampo());
            ps.setInt(2, lote.getIdVariedad());
            ps.setInt(3, lote.getIdCampana());
            ps.setString(4, lote.getObservaciones());
            ps.setInt(5, lote.getId());
        });
    }

    @Override
    public void actualizarEstado(int idLote, EstadoLote estado) {
        actualizar("UPDATE lote SET estado = ? WHERE id_lote = ?", ps -> {
            ps.setString(1, estado.name());
            ps.setInt(2, idLote);
        });
    }

    @Override
    public Optional<Lote> buscarPorId(int idLote) {
        String sql = "SELECT id_lote, codigo, id_campo, id_variedad, id_campana, id_responsable, estado, "
                + "fecha_creacion, observaciones FROM lote WHERE id_lote = ?";
        return buscarUno(sql, ps -> ps.setInt(1, idLote), rs -> {
            Lote l = new Lote();
            l.setId(rs.getInt("id_lote"));
            l.setCodigo(rs.getString("codigo"));
            l.setIdCampo(rs.getInt("id_campo"));
            l.setIdVariedad(rs.getInt("id_variedad"));
            l.setIdCampana(rs.getInt("id_campana"));
            l.setIdResponsable(rs.getInt("id_responsable"));
            l.setEstado(EstadoLote.valueOf(rs.getString("estado")));
            l.setFechaCreacion(fechaHora(rs, "fecha_creacion"));
            l.setObservaciones(rs.getString("observaciones"));
            return l;
        });
    }

    @Override
    public Optional<LoteResumen> buscarResumenPorId(int idLote) {
        return buscarUno(SELECT_RESUMEN + FROM_RESUMEN + "WHERE l.id_lote = ?",
                ps -> ps.setInt(1, idLote), LoteDAOJdbc::mapearResumen);
    }

    @Override
    public Optional<LoteResumen> buscarResumenPorCodigo(String codigo) {
        return buscarUno(SELECT_RESUMEN + FROM_RESUMEN + "WHERE l.codigo = ?",
                ps -> ps.setString(1, codigo), LoteDAOJdbc::mapearResumen);
    }

    @Override
    public Optional<String> ultimoCodigoConPrefijo(String prefijo) {
        // CHAR_LENGTH primero para que "LO-2026-1000" quede por encima de "LO-2026-999".
        String sql = "SELECT codigo FROM lote WHERE codigo LIKE ? "
                + "ORDER BY CHAR_LENGTH(codigo) DESC, codigo DESC LIMIT 1";
        return buscarUno(sql, ps -> ps.setString(1, prefijo.replace("%", "\\%").replace("_", "\\_") + "%"),
                rs -> rs.getString("codigo"));
    }

    @Override
    public Pagina<LoteResumen> buscar(FiltroLote filtro) {
        List<Object> params = new ArrayList<>();
        String where = construirWhere(filtro, params);

        int total = buscarUno("SELECT COUNT(*) AS total " + FROM_RESUMEN + where,
                ps -> asignar(ps, params), rs -> rs.getInt("total")).orElse(0);

        List<Object> paramsPagina = new ArrayList<>(params);
        paramsPagina.add(filtro.getTamanio());
        paramsPagina.add(filtro.getOffset());
        List<LoteResumen> elementos = listar(SELECT_RESUMEN + FROM_RESUMEN + where + ORDEN + "LIMIT ? OFFSET ?",
                ps -> asignar(ps, paramsPagina), LoteDAOJdbc::mapearResumen);

        return new Pagina<>(elementos, filtro.getPagina(), filtro.getTamanio(), total);
    }

    @Override
    public List<LoteResumen> listar(FiltroLote filtro) {
        List<Object> params = new ArrayList<>();
        String where = construirWhere(filtro, params);
        return listar(SELECT_RESUMEN + FROM_RESUMEN + where + ORDEN, ps -> asignar(ps, params),
                LoteDAOJdbc::mapearResumen);
    }

    @Override
    public List<LoteResumen> listarPorEstados(Set<EstadoLote> estados) {
        if (estados == null || estados.isEmpty()) {
            return Collections.emptyList();
        }
        List<Object> params = estados.stream().map(Enum::name).collect(Collectors.toList());
        String marcadores = String.join(", ", Collections.nCopies(params.size(), "?"));
        return listar(SELECT_RESUMEN + FROM_RESUMEN + "WHERE l.estado IN (" + marcadores + ") "
                + "ORDER BY l.codigo", ps -> asignar(ps, params), LoteDAOJdbc::mapearResumen);
    }

    // --------------------------------------------------------------------

    /** Construye el WHERE con marcadores "?"; los valores van en {@code params}. */
    private static String construirWhere(FiltroLote filtro, List<Object> params) {
        StringBuilder where = new StringBuilder("WHERE 1 = 1 ");
        if (filtro.getTexto() != null) {
            where.append("AND (l.codigo LIKE ? OR v.nombre LIKE ?) ");
            String patron = patronLike(filtro.getTexto());
            params.add(patron);
            params.add(patron);
        }
        if (filtro.getIdFundo() != null) {
            where.append("AND f.id_fundo = ? ");
            params.add(filtro.getIdFundo());
        }
        if (filtro.getEstado() != null) {
            where.append("AND l.estado = ? ");
            params.add(filtro.getEstado().name());
        }
        return where.toString();
    }

    private static void asignar(java.sql.PreparedStatement ps, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            ps.setObject(i + 1, params.get(i));
        }
    }

    private static LoteResumen mapearResumen(ResultSet rs) throws SQLException {
        LoteResumen r = new LoteResumen();
        r.setId(rs.getInt("id_lote"));
        r.setCodigo(rs.getString("codigo"));
        r.setEstado(EstadoLote.valueOf(rs.getString("estado")));
        r.setFechaCreacion(fechaHora(rs, "fecha_creacion"));
        r.setObservaciones(rs.getString("observaciones"));
        r.setIdFundo(rs.getInt("id_fundo"));
        r.setFundo(rs.getString("fundo"));
        r.setIdCampo(rs.getInt("id_campo"));
        r.setCampo(rs.getString("campo"));
        r.setIdVariedad(rs.getInt("id_variedad"));
        r.setVariedad(rs.getString("variedad"));
        r.setIdCampana(rs.getInt("id_campana"));
        r.setCampana(rs.getString("campana"));
        r.setResponsable(rs.getString("responsable"));
        r.setKgCosechados(decimal(rs, "kg_cosechados"));
        return r;
    }
}
