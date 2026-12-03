package pe.inkasberries.trazabilidad.service;

import pe.inkasberries.trazabilidad.model.Cosecha;
import pe.inkasberries.trazabilidad.model.dto.CosechaDetalle;
import pe.inkasberries.trazabilidad.model.dto.CosechaForm;
import pe.inkasberries.trazabilidad.model.dto.UsuarioSesion;

import java.util.List;

/** Caso de uso CU-04: registrar cosecha (RF-07, RF-22). */
public interface CosechaService {

    Cosecha registrar(CosechaForm form, UsuarioSesion usuario);

    List<CosechaDetalle> listarPorLote(int idLote);

    List<CosechaDetalle> listarRecientes(int limite);
}
