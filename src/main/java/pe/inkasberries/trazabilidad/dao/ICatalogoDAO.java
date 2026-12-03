package pe.inkasberries.trazabilidad.dao;

import pe.inkasberries.trazabilidad.model.Catalogo;

import java.util.List;

/**
 * Consulta de maestros activos (solo lectura). Interfaz separada de la de
 * lotes por Segregación de Interfaces: quien solo necesita catálogos no
 * depende de operaciones de escritura.
 */
public interface ICatalogoDAO {

    List<Catalogo> listarFundos();

    /** @return campos activos; {@link Catalogo#getGrupo()} contiene el nombre del fundo. */
    List<Catalogo> listarCampos();

    List<Catalogo> listarVariedades();

    List<Catalogo> listarCampanas();

    boolean existeCampoActivo(int idCampo);

    boolean existeVariedadActiva(int idVariedad);

    boolean existeCampanaActiva(int idCampana);
}
