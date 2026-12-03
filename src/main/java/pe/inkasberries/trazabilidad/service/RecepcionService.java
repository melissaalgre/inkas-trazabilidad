package pe.inkasberries.trazabilidad.service;

import pe.inkasberries.trazabilidad.model.Recepcion;
import pe.inkasberries.trazabilidad.model.dto.LoteResumen;
import pe.inkasberries.trazabilidad.model.dto.RecepcionForm;
import pe.inkasberries.trazabilidad.model.dto.UsuarioSesion;

import java.util.List;

/** CU-05: registrar recepción en planta (RF-08). */
public interface RecepcionService {

    Recepcion registrar(RecepcionForm form, UsuarioSesion usuario);

    /** @return lotes en cosecha, listos para recibir */
    List<LoteResumen> lotesPendientes();

    List<Recepcion> listarPorLote(int idLote);

    List<Recepcion> listarRecientes(int limite);
}
