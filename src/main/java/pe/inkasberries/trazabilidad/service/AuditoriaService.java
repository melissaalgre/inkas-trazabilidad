package pe.inkasberries.trazabilidad.service;

import pe.inkasberries.trazabilidad.model.Auditoria;

import java.util.List;

/** Registro y consulta de operaciones críticas (RF-20, CU-11). */
public interface AuditoriaService {

    void registrar(Integer idUsuario, Auditoria.Accion accion, String entidad,
                   Integer registroId, String detalle, String ip);

    List<Auditoria> listarRecientes(int limite);
}
