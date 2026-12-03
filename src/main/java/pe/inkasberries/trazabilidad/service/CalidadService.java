package pe.inkasberries.trazabilidad.service;

import pe.inkasberries.trazabilidad.model.ControlCalidad;
import pe.inkasberries.trazabilidad.model.dto.CalidadForm;
import pe.inkasberries.trazabilidad.model.dto.LoteResumen;
import pe.inkasberries.trazabilidad.model.dto.UsuarioSesion;

import java.util.List;

/** CU-06: registrar control de calidad (RF-09, RF-10). */
public interface CalidadService {

    ControlCalidad registrar(CalidadForm form, UsuarioSesion usuario);

    /** @return lotes recibidos, en calidad u observados (pendientes de evaluar) */
    List<LoteResumen> lotesPendientes();

    List<ControlCalidad> listarPorLote(int idLote);

    List<ControlCalidad> listarRecientes(int limite);
}
