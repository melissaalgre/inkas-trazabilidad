package pe.inkasberries.trazabilidad.service.impl;

import org.apache.commons.lang3.StringUtils;
import pe.inkasberries.trazabilidad.dao.IAuditoriaDAO;
import pe.inkasberries.trazabilidad.model.Auditoria;
import pe.inkasberries.trazabilidad.service.AuditoriaService;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/** Implementación de {@link AuditoriaService}. */
public class AuditoriaServiceImpl implements AuditoriaService {

    private static final int LARGO_DETALLE = 500;

    private final IAuditoriaDAO auditoriaDAO;
    private final Clock reloj;

    public AuditoriaServiceImpl(IAuditoriaDAO auditoriaDAO, Clock reloj) {
        this.auditoriaDAO = auditoriaDAO;
        this.reloj = reloj;
    }

    @Override
    public void registrar(Integer idUsuario, Auditoria.Accion accion, String entidad,
                          Integer registroId, String detalle, String ip) {
        auditoriaDAO.registrar(new Auditoria(idUsuario, accion, entidad, registroId,
                StringUtils.abbreviate(detalle, LARGO_DETALLE), StringUtils.left(ip, 45),
                LocalDateTime.now(reloj)));
    }

    @Override
    public List<Auditoria> listarRecientes(int limite) {
        return auditoriaDAO.listarRecientes(Math.max(1, Math.min(limite, 200)));
    }
}
