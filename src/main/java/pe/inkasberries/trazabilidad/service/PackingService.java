package pe.inkasberries.trazabilidad.service;

import pe.inkasberries.trazabilidad.model.Packing;
import pe.inkasberries.trazabilidad.model.dto.LoteResumen;
import pe.inkasberries.trazabilidad.model.dto.PackingForm;
import pe.inkasberries.trazabilidad.model.dto.UsuarioSesion;

import java.util.List;

/** CU-07: registrar packing (RF-11, RF-12). */
public interface PackingService {

    Packing registrar(PackingForm form, UsuarioSesion usuario);

    /** @return lotes con calidad aprobada, listos para empacar */
    List<LoteResumen> lotesPendientes();

    List<Packing> listarPorLote(int idLote);

    List<Packing> listarRecientes(int limite);
}
