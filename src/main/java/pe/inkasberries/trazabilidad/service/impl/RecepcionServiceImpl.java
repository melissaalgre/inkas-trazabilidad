package pe.inkasberries.trazabilidad.service.impl;

import com.google.common.base.Preconditions;
import com.google.common.collect.Sets;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pe.inkasberries.trazabilidad.dao.IRecepcionDAO;
import pe.inkasberries.trazabilidad.exception.ReglaNegocioException;
import pe.inkasberries.trazabilidad.model.Auditoria.Accion;
import pe.inkasberries.trazabilidad.model.EstadoLote;
import pe.inkasberries.trazabilidad.model.Recepcion;
import pe.inkasberries.trazabilidad.model.dto.LoteResumen;
import pe.inkasberries.trazabilidad.model.dto.RecepcionForm;
import pe.inkasberries.trazabilidad.model.dto.UsuarioSesion;
import pe.inkasberries.trazabilidad.service.AuditoriaService;
import pe.inkasberries.trazabilidad.service.GestorTransacciones;
import pe.inkasberries.trazabilidad.service.LoteService;
import pe.inkasberries.trazabilidad.service.RecepcionService;
import pe.inkasberries.trazabilidad.util.FuncionesVista;
import pe.inkasberries.trazabilidad.util.Validador;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Recepción en planta. Reglas:
 * <ul>
 *   <li>Solo se reciben lotes en estado EN_COSECHA.</li>
 *   <li>Los kilos recibidos no pueden superar los kilos cosechados.</li>
 *   <li>El lote pasa a RECIBIDO y queda en el historial y la auditoría.</li>
 * </ul>
 */
public class RecepcionServiceImpl implements RecepcionService {

    private static final Logger LOG = LoggerFactory.getLogger(RecepcionServiceImpl.class);

    private final IRecepcionDAO recepcionDAO;
    private final LoteService loteService;
    private final AuditoriaService auditoria;
    private final GestorTransacciones transacciones;
    private final Clock reloj;

    public RecepcionServiceImpl(IRecepcionDAO recepcionDAO, LoteService loteService, AuditoriaService auditoria,
                                GestorTransacciones transacciones, Clock reloj) {
        this.recepcionDAO = recepcionDAO;
        this.loteService = loteService;
        this.auditoria = auditoria;
        this.transacciones = transacciones;
        this.reloj = reloj;
    }

    @Override
    public Recepcion registrar(RecepcionForm form, UsuarioSesion usuario) {
        Preconditions.checkNotNull(form, "form");
        Preconditions.checkNotNull(usuario, "usuario");
        Validador v = new Validador().requerido(form.getIdLote(), "Seleccione el lote.")
                .requerido(form.getCondicion(), "Seleccione la condición del lote.");
        ReglasKg.positivo(v, form.getKgRecibidos(), "los kilos recibidos");
        v.largoMaximo(form.getObservaciones(), 500, "Las observaciones").validar();

        LoteResumen lote = loteService.obtenerResumen(form.getIdLote());
        if (lote.getEstado() != EstadoLote.EN_COSECHA) {
            throw new ReglaNegocioException("Solo se pueden recibir lotes \"En cosecha\". El lote " + lote.getCodigo()
                    + " está \"" + lote.getEstado().getEtiqueta() + "\".");
        }
        if (form.getKgRecibidos().compareTo(lote.getKgCosechados()) > 0) {
            throw new ReglaNegocioException("Los kilos recibidos no pueden superar los cosechados ("
                    + FuncionesVista.kg(lote.getKgCosechados()) + " kg).");
        }

        Recepcion r = new Recepcion();
        r.setIdLote(lote.getId());
        r.setIdUsuario(usuario.getId());
        r.setFechaHora(LocalDateTime.now(reloj));
        r.setKgRecibidos(ReglasKg.escala(form.getKgRecibidos()));
        r.setCondicion(form.getCondicion());
        r.setObservaciones(StringUtils.trimToNull(form.getObservaciones()));

        return transacciones.enTransaccion(() -> {
            r.setId(recepcionDAO.insertar(r));
            loteService.cambiarEstado(lote.getId(), EstadoLote.RECIBIDO, usuario,
                    "Ingreso a planta: " + FuncionesVista.kg(r.getKgRecibidos()) + " kg, condición " + r.getCondicion().getEtiqueta());
            auditoria.registrar(usuario.getId(), Accion.CREAR, "recepcion", r.getId(),
                    lote.getCodigo() + ": " + r.getKgRecibidos().toPlainString() + " kg recibidos", null);
            LOG.info("Recepción {} registrada para el lote {}", r.getId(), lote.getCodigo());
            return r;
        });
    }

    @Override
    public List<LoteResumen> lotesPendientes() {
        return loteService.listarPorEstados(Sets.immutableEnumSet(EstadoLote.EN_COSECHA));
    }

    @Override
    public List<Recepcion> listarPorLote(int idLote) {
        return recepcionDAO.listarPorLote(idLote);
    }

    @Override
    public List<Recepcion> listarRecientes(int limite) {
        return recepcionDAO.listarRecientes(Math.max(1, Math.min(limite, 100)));
    }
}
