package pe.inkasberries.trazabilidad.service;

import pe.inkasberries.trazabilidad.model.Catalogo;

import java.util.List;

/** Consulta de maestros para formularios y filtros. */
public interface CatalogoService {

    List<Catalogo> fundos();

    List<Catalogo> campos();

    List<Catalogo> variedades();

    List<Catalogo> campanas();
}
