package pe.inkasberries.trazabilidad.dao.jdbc;

import pe.inkasberries.trazabilidad.config.ProveedorConexion;
import pe.inkasberries.trazabilidad.dao.IUsuarioDAO;
import pe.inkasberries.trazabilidad.model.RolUsuario;
import pe.inkasberries.trazabilidad.model.Usuario;

import java.util.Optional;

/** Implementación MySQL de {@link IUsuarioDAO}. */
public class UsuarioDAOJdbc extends JdbcDaoBase implements IUsuarioDAO {

    private static final String SQL_POR_CORREO =
            "SELECT u.id_usuario, u.nombre, u.correo, u.password_hash, u.estado, r.nombre AS rol "
                    + "FROM usuario u JOIN rol r ON r.id_rol = u.id_rol "
                    + "WHERE u.correo = ?";

    private static final String SQL_ACCESO =
            "UPDATE usuario SET ultimo_acceso = CURRENT_TIMESTAMP WHERE id_usuario = ?";

    public UsuarioDAOJdbc(ProveedorConexion proveedor) {
        super(proveedor);
    }

    @Override
    public Optional<Usuario> buscarPorCorreo(String correo) {
        return buscarUno(SQL_POR_CORREO, ps -> ps.setString(1, correo), rs -> new Usuario(
                rs.getInt("id_usuario"),
                rs.getString("nombre"),
                rs.getString("correo"),
                rs.getString("password_hash"),
                RolUsuario.valueOf(rs.getString("rol")),
                "ACTIVO".equals(rs.getString("estado"))));
    }

    @Override
    public void registrarAcceso(int idUsuario) {
        actualizar(SQL_ACCESO, ps -> ps.setInt(1, idUsuario));
    }
}
