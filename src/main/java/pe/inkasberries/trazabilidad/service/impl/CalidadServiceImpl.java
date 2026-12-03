package pe.inkasberries.trazabilidad.service.impl;

import com.google.common.base.Preconditions;
import com.google.common.collect.Sets;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pe.inkasberries.trazabilidad.dao.ICalidadDAO;
import pe.inkasberries.trazabilidad.dao.IRecepcionDAO;
import pe.inkasberries.trazabilidad.exception.ReglaNegocioException;
import pe.inkasberries.trazabilidad.model.Auditoria.Accion;
import pe.inkasberries.trazabilidad.model.ControlCalidad;
import pe.inkasberries.trazabilidad.model.EstadoLote;
import pe.inkasberries.trazabilidad.model.ResultadoCalidad;
import pe.inkasberries.trazabilidad.model.dto.CalidadForm;
import pe.inkasberries.trazabilidad.model.dto.LoteResumen;
import pe.inkasberries.trazabilidad.model.dto.UsuarioSesion;
import pe.inkasberries.trazabilidad.service.AuditoriaService;
import pe.inkasberries.trazabilidad.service.CalidadService;
import pe.inkasberries.trazabilidad.service.GestorTransacciones;
import pe.inkasberries.trazabilidad.service.LoteService;
import pe.inkasberries.trazabilidad.util.FuncionesVista;
import pe.inkasberries.trazabilidad.util.Validador;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * Control de calidad. Reglas:
 * <ul>
 *   <li>Se evalúan lotes RECIBIDO, EN_CALIDAD u OBSERVADO (reevaluación).</li>
 *   <li>Aprobados + observados + rechazados &gt; 0 y ≤ kilos recibidos.</li>
 *   <li>APROBADO exige kilos aprobados; OBSERVADO exige kilos observados;
 *       RECHAZADO no admite kilos aprobados.</li>
 *   <li>El lote pasa por EN_CALIDAD y luego al estado del resultado (RF-10).</li>
 * </ul>
 */
public class CalidadServiceImpl implements CalidadService {

    private static final Logger LOG = LoggerFactory.getLogger(CalidadServiceImpl.class);
    static final Set<EstadoLote> EVALUABLES = Sets.immutableEnumSet(EstadoLote.RECIBIDO, EstadoLote.EN_CALIDAD, EstadoLote.OBSERVADO);

    private final ICalidadDAO calidadDAO;
    private final IRecepcionDAO recepcionDAO;
    private final LoteService loteService;
    private final AuditoriaService auditoria;
    private final GestorTransacciones transacciones;
    private final Clock reloj;

    public CalidadServiceImpl(ICalidadDAO calidadDAO, IRecepcionDAO recepcionDAO, LoteService loteService,
                              AuditoriaService auditoria, GestorTransacciones transacciones, Clock reloj) {
        this.calidadDAO = calidadDAO;
        this.recepcionDAO = recepcionDAO;
        this.loteService = loteService;
        this.auditoria = auditoria;
        this.transacciones = transacciones;
        this.reloj = reloj;
    }

    @Override
    public ControlCalidad registrar(CalidadForm form, UsuarioSesion usuario) {
        Preconditions.checkNotNull(form, "form");
        Preconditions.checkNotNull(usuario, "usuario");
        BigDecimal apr = ReglasKg.escala(form.getKgAprobados());
        BigDecimal obs = ReglasKg.escala(form.getKgObservados());
        BigDecimal rec = ReglasKg.escala(form.getKgRechazados());
        BigDecimal total = apr.add(obs).add(rec);
        ResultadoCalidad resultado = form.getResultado();

        Validador v = new Validador().requerido(form.getIdLote(), "Seleccione el lote.")
                .requerido(resultado, "Seleccione el resultado de la evaluación.");
        ReglasKg.noNegativo(v, form.getKgAprobados(), "Los kilos aprobados");
        ReglasKg.noNegativo(v, form.getKgObservados(), "Los kilos observados");
        ReglasKg.noNegativo(v, form.getKgRechazados(), "Los kilos rechazados");
        v.condicion(total.signum() > 0, "Ingrese los kilos evaluados (aprobados, observados o rechazados).")
                .condicion(resultado != ResultadoCalidad.APROBADO || apr.signum() > 0, "Un resultado Aprobado debe tener kilos aprobados.")
                .condicion(resultado != ResultadoCalidad.OBSERVADO || obs.signum() > 0, "Un resultado Observado debe tener kilos observados.")
                .condicion(resultado != ResultadoCalidad.RECHAZADO || apr.signum() == 0, "Un resultado Rechazado no puede tener kilos aprobados.")
                .largoMaximo(form.getObservaciones(), 500, "Las observaciones")
                .validar();

        LoteResumen lote = loteService.obtenerResumen(form.getIdLote());
        if (!EVALUABLES.contains(lote.getEstado())) {
            throw new ReglaNegocioException("El lote " + lote.getCodigo() + " está \"" + lote.getEstado().getEtiqueta()
                    + "\" y no puede evaluarse. Debe estar Recibido, En calidad u Observado.");
        }
        BigDecimal recibidos = recepcionDAO.totalKgPorLote(lote.getId());
        if (total.compareTo(recibidos) > 0) {
            throw new ReglaNegocioException("Los kilos evaluados (" + FuncionesVista.kg(total)
                    + " kg) no pueden superar los recibidos (" + FuncionesVista.kg(recibidos) + " kg).");
        }

        ControlCalidad c = new ControlCalidad();
        c.setIdLote(lote.getId());
        c.setIdUsuario(usuario.getId());
        c.setFechaControl(LocalDateTime.now(reloj));
        c.setResultado(resultado);
        c.setKgAprobados(apr);
        c.setKgObservados(obs);
        c.setKgRechazados(rec);
        c.setPorcentajeCalidad(ControlCalidad.calcularPorcentaje(apr, total));
        c.setObservaciones(StringUtils.trimToNull(form.getObservaciones()));

        return transacciones.enTransaccion(() -> {
            if (lote.getEstado() != EstadoLote.EN_CALIDAD) {
                loteService.cambiarEstado(lote.getId(), EstadoLote.EN_CALIDAD, usuario,
                        lote.getEstado() == EstadoLote.OBSERVADO ? "Reevaluación de calidad" : "Inicio de evaluación");
            }
            c.setId(calidadDAO.insertar(c));
            loteService.cambiarEstado(lote.getId(), resultado.getEstadoResultante(), usuario,
                    "Calidad " + c.getPorcentajeCalidad().toPlainString() + " %"
                            + (c.getObservaciones() == null ? "" : ": " + c.getObservaciones()));
            auditoria.registrar(usuario.getId(), Accion.CREAR, "control_calidad", c.getId(),
                    lote.getCodigo() + ": " + resultado.name() + " (" + c.getPorcentajeCalidad().toPlainString() + " %)", null);
            LOG.info("Control de calidad {} del lote {}: {}", c.getId(), lote.getCodigo(), resultado);
            return c;
        });
    }

    @Override
    public List<LoteResumen> lotesPendientes() {
        return loteService.listarPorEstados(EVALUABLES);
    }

    @Override
    public List<ControlCalidad> listarPorLote(int idLote) {
        return calidadDAO.listarPorLote(idLote);
    }

    @Override
    public List<ControlCalidad> listarRecientes(int limite) {
        return calidadDAO.listarRecientes(Math.max(1, Math.min(limite, 100)));
    }
}
