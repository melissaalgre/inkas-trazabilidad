package pe.inkasberries.trazabilidad.service.impl;

import com.google.common.base.Preconditions;
import com.google.common.collect.Sets;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pe.inkasberries.trazabilidad.dao.ICalidadDAO;
import pe.inkasberries.trazabilidad.dao.IPackingDAO;
import pe.inkasberries.trazabilidad.exception.ReglaNegocioException;
import pe.inkasberries.trazabilidad.model.Auditoria.Accion;
import pe.inkasberries.trazabilidad.model.ControlCalidad;
import pe.inkasberries.trazabilidad.model.EstadoLote;
import pe.inkasberries.trazabilidad.model.Packing;
import pe.inkasberries.trazabilidad.model.dto.LoteResumen;
import pe.inkasberries.trazabilidad.model.dto.PackingForm;
import pe.inkasberries.trazabilidad.model.dto.UsuarioSesion;
import pe.inkasberries.trazabilidad.service.AuditoriaService;
import pe.inkasberries.trazabilidad.service.GestorTransacciones;
import pe.inkasberries.trazabilidad.service.LoteService;
import pe.inkasberries.trazabilidad.service.PackingService;
import pe.inkasberries.trazabilidad.util.FuncionesVista;
import pe.inkasberries.trazabilidad.util.Validador;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/**
 * Packing. Reglas:
 * <ul>
 *   <li>RF-11: solo se empacan lotes con calidad APROBADA.</li>
 *   <li>Kilos procesados ≤ kilos aprobados en la última evaluación.</li>
 *   <li>Kilos empacados ≤ kilos procesados.</li>
 *   <li>La fecha no puede ser futura ni anterior al control de calidad.</li>
 * </ul>
 */
public class PackingServiceImpl implements PackingService {

    private static final Logger LOG = LoggerFactory.getLogger(PackingServiceImpl.class);

    private final IPackingDAO packingDAO;
    private final ICalidadDAO calidadDAO;
    private final LoteService loteService;
    private final AuditoriaService auditoria;
    private final GestorTransacciones transacciones;
    private final Clock reloj;

    public PackingServiceImpl(IPackingDAO packingDAO, ICalidadDAO calidadDAO, LoteService loteService,
                              AuditoriaService auditoria, GestorTransacciones transacciones, Clock reloj) {
        this.packingDAO = packingDAO;
        this.calidadDAO = calidadDAO;
        this.loteService = loteService;
        this.auditoria = auditoria;
        this.transacciones = transacciones;
        this.reloj = reloj;
    }

    @Override
    public Packing registrar(PackingForm form, UsuarioSesion usuario) {
        Preconditions.checkNotNull(form, "form");
        Preconditions.checkNotNull(usuario, "usuario");
        LocalDate hoy = LocalDate.now(reloj);
        BigDecimal proc = form.getKgProcesados();
        BigDecimal emp = form.getKgEmpacados();

        Validador v = new Validador().requerido(form.getIdLote(), "Seleccione el lote.")
                .requerido(form.getFecha(), "Ingrese la fecha de empaque.")
                .condicion(form.getFecha() == null || !form.getFecha().isAfter(hoy), "La fecha de empaque no puede ser futura.")
                .condicion(Packing.PRESENTACIONES.contains(form.getPresentacion()), "Seleccione una presentación válida.");
        ReglasKg.positivo(v, proc, "los kilos procesados");
        ReglasKg.positivo(v, emp, "los kilos empacados");
        v.condicion(proc == null || emp == null || emp.compareTo(proc) <= 0, "Los kilos empacados no pueden superar los procesados.")
                .largoMaximo(form.getObservaciones(), 500, "Las observaciones")
                .validar();

        LoteResumen lote = loteService.obtenerResumen(form.getIdLote());
        if (!lote.getEstado().permitePacking()) {
            throw new ReglaNegocioException("Solo se pueden empacar lotes con calidad Aprobada (RF-11). El lote "
                    + lote.getCodigo() + " está \"" + lote.getEstado().getEtiqueta() + "\".");
        }
        ControlCalidad calidad = calidadDAO.ultimoPorLote(lote.getId())
                .orElseThrow(() -> new ReglaNegocioException("El lote no tiene un control de calidad registrado."));
        if (proc.compareTo(calidad.getKgAprobados()) > 0) {
            throw new ReglaNegocioException("Los kilos procesados no pueden superar los aprobados en calidad ("
                    + FuncionesVista.kg(calidad.getKgAprobados()) + " kg).");
        }
        if (form.getFecha().isBefore(calidad.getFechaControl().toLocalDate())) {
            throw new ReglaNegocioException("La fecha de empaque no puede ser anterior al control de calidad.");
        }

        Packing p = new Packing();
        p.setIdLote(lote.getId());
        p.setIdUsuario(usuario.getId());
        p.setFecha(form.getFecha());
        p.setKgProcesados(ReglasKg.escala(proc));
        p.setKgEmpacados(ReglasKg.escala(emp));
        p.setPresentacion(form.getPresentacion());
        p.setObservaciones(StringUtils.trimToNull(form.getObservaciones()));

        return transacciones.enTransaccion(() -> {
            p.setId(packingDAO.insertar(p));
            loteService.cambiarEstado(lote.getId(), EstadoLote.EMPACADO, usuario,
                    p.getPresentacion() + ": " + FuncionesVista.kg(p.getKgEmpacados()) + " kg empacados");
            auditoria.registrar(usuario.getId(), Accion.CREAR, "packing", p.getId(),
                    lote.getCodigo() + ": " + p.getKgEmpacados().toPlainString() + " kg en " + p.getPresentacion(), null);
            LOG.info("Packing {} registrado para el lote {}", p.getId(), lote.getCodigo());
            return p;
        });
    }

    @Override
    public List<LoteResumen> lotesPendientes() {
        return loteService.listarPorEstados(Sets.immutableEnumSet(EstadoLote.APROBADO));
    }

    @Override
    public List<Packing> listarPorLote(int idLote) {
        return packingDAO.listarPorLote(idLote);
    }

    @Override
    public List<Packing> listarRecientes(int limite) {
        return packingDAO.listarRecientes(Math.max(1, Math.min(limite, 100)));
    }
}
