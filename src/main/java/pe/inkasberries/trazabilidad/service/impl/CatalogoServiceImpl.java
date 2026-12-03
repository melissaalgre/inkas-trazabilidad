package pe.inkasberries.trazabilidad.service.impl;

import pe.inkasberries.trazabilidad.dao.ICatalogoDAO;
import pe.inkasberries.trazabilidad.model.Catalogo;
import pe.inkasberries.trazabilidad.service.CatalogoService;

import java.util.List;

/** Implementación de {@link CatalogoService}. */
public class CatalogoServiceImpl implements CatalogoService {

    private final ICatalogoDAO catalogoDAO;

    public CatalogoServiceImpl(ICatalogoDAO catalogoDAO) {
        this.catalogoDAO = catalogoDAO;
    }

    @Override
    public List<Catalogo> fundos() {
        return catalogoDAO.listarFundos();
    }

    @Override
    public List<Catalogo> campos() {
        return catalogoDAO.listarCampos();
    }

    @Override
    public List<Catalogo> variedades() {
        return catalogoDAO.listarVariedades();
    }

    @Override
    public List<Catalogo> campanas() {
        return catalogoDAO.listarCampanas();
    }
}
