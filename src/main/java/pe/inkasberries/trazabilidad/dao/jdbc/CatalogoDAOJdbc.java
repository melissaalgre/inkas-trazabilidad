package pe.inkasberries.trazabilidad.dao.jdbc;

import pe.inkasberries.trazabilidad.config.ProveedorConexion;
import pe.inkasberries.trazabilidad.dao.ICatalogoDAO;
import pe.inkasberries.trazabilidad.model.Catalogo;

import java.util.List;

/** Implementación MySQL de {@link ICatalogoDAO}. */
public class CatalogoDAOJdbc extends JdbcDaoBase implements ICatalogoDAO {

    public CatalogoDAOJdbc(ProveedorConexion proveedor) {
        super(proveedor);
    }

    @Override
    public List<Catalogo> listarFundos() {
        return listar("SELECT id_fundo, nombre FROM fundo WHERE estado = 'ACTIVO' ORDER BY nombre",
                SIN_PARAMETROS, rs -> new Catalogo(rs.getInt("id_fundo"), rs.getString("nombre")));
    }

    @Override
    public List<Catalogo> listarCampos() {
        return listar("SELECT c.id_campo, c.nombre, f.nombre AS fundo FROM campo c "
                        + "JOIN fundo f ON f.id_fundo = c.id_fundo "
                        + "WHERE c.estado = 'ACTIVO' AND f.estado = 'ACTIVO' ORDER BY f.nombre, c.nombre",
                SIN_PARAMETROS,
                rs -> new Catalogo(rs.getInt("id_campo"), rs.getString("nombre"), rs.getString("fundo")));
    }

    @Override
    public List<Catalogo> listarVariedades() {
        return listar("SELECT id_variedad, nombre FROM variedad WHERE estado = 'ACTIVO' ORDER BY nombre",
                SIN_PARAMETROS, rs -> new Catalogo(rs.getInt("id_variedad"), rs.getString("nombre")));
    }

    @Override
    public List<Catalogo> listarCampanas() {
        return listar("SELECT id_campana, nombre FROM campana WHERE estado = 'ACTIVO' ORDER BY fecha_inicio DESC",
                SIN_PARAMETROS, rs -> new Catalogo(rs.getInt("id_campana"), rs.getString("nombre")));
    }

    @Override
    public boolean existeCampoActivo(int idCampo) {
        return existe("SELECT 1 FROM campo WHERE id_campo = ? AND estado = 'ACTIVO'", idCampo);
    }

    @Override
    public boolean existeVariedadActiva(int idVariedad) {
        return existe("SELECT 1 FROM variedad WHERE id_variedad = ? AND estado = 'ACTIVO'", idVariedad);
    }

    @Override
    public boolean existeCampanaActiva(int idCampana) {
        return existe("SELECT 1 FROM campana WHERE id_campana = ? AND estado = 'ACTIVO'", idCampana);
    }

    private boolean existe(String sql, int id) {
        return buscarUno(sql, ps -> ps.setInt(1, id), rs -> Boolean.TRUE).isPresent();
    }
}
