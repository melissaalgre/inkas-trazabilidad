package pe.inkasberries.trazabilidad.service.impl;

import com.google.common.base.Preconditions;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pe.inkasberries.trazabilidad.dao.ICosechaDAO;
import pe.inkasberries.trazabilidad.exception.ReglaNegocioException;
import pe.inkasberries.trazabilidad.model.Auditoria.Accion;
import pe.inkasberries.trazabilidad.model.Cosecha;
import pe.inkasberries.trazabilidad.model.EstadoLote;
import pe.inkasberries.trazabilidad.model.Lote;
import pe.inkasberries.trazabilidad.model.dto.CosechaDetalle;
import pe.inkasberries.trazabilidad.model.dto.CosechaForm;
import pe.inkasberries.trazabilidad.model.dto.UsuarioSesion;
import pe.inkasberries.trazabilidad.service.AuditoriaService;
import pe.inkasberries.trazabilidad.service.CosechaService;
import pe.inkasberries.trazabilidad.service.GestorTransacciones;
import pe.inkasberries.trazabilidad.service.LoteService;
import pe.inkasberries.trazabilidad.util.Validador;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Registro de cosecha por lote (RF-07). Reglas:
 * <ul>
 *   <li>El lote debe existir y estar REGISTRADO o EN_COSECHA.</li>
 *   <li>La fecha no puede ser futura ni anterior a la creación del lote.</li>
 *   <li>Los kilos deben ser mayores que 0, con máximo 2 decimales.</li>
 *   <li>La primera cosecha cambia el lote a EN_COSECHA (con historial).</li>
 * </ul>
 */
public class CosechaServiceImpl implements CosechaService {

    private static final Logger LOG = LoggerFactory.getLogger(CosechaServiceImpl.class);
    static final BigDecimal KG_MAXIMO_POR_REGISTRO = new BigDecimal("50000");

    private final ICosechaDAO cosechaDAO;
    private final LoteService loteService;
    private final AuditoriaService auditoria;
    private final GestorTransacciones transacciones;
    private final Clock reloj;

    public CosechaServiceImpl(ICosechaDAO cosechaDAO, LoteService loteService, AuditoriaService auditoria,
                              GestorTransacciones transacciones, Clock reloj) {
        this.cosechaDAO = cosechaDAO;
        this.loteService = loteService;
        this.auditoria = auditoria;
        this.transacciones = transacciones;
        this.reloj = reloj;
    }

    @Override
    public Cosecha registrar(CosechaForm form, UsuarioSesion usuario) {
        Preconditions.checkNotNull(form, "form");
        Preconditions.checkNotNull(usuario, "usuario");
        LocalDate hoy = LocalDate.now(reloj);
        BigDecimal kg = form.getKgCosechados();

        new Validador()
                .requerido(form.getIdLote(), "Seleccione el lote.")
                .requerido(form.getFecha(), "Ingrese la fecha de cosecha.")
                .requerido(form.getTurno(), "Seleccione el turno.")
                .requerido(kg, "Ingrese los kilos cosechados.")
                .condicion(form.getFecha() == null || !form.getFecha().isAfter(hoy),
                        "La fecha de cosecha no puede ser futura.")
                .condicion(kg == null || kg.signum() > 0, "Los kilos cosechados deben ser mayores que 0.")
                .condicion(kg == null || kg.compareTo(KG_MAXIMO_POR_REGISTRO) <= 0,
                        "Los kilos cosechados no pueden superar 50,000 kg por registro.")
                .condicion(kg == null || kg.stripTrailingZeros().scale() <= 2,
                        "Los kilos admiten como máximo 2 decimales.")
                .largoMaximo(form.getObservaciones(), 500, "Las observaciones")
                .validar();

        Lote lote = loteService.obtener(form.getIdLote());
        if (!lote.getEstado().permiteCosecha()) {
            throw new ReglaNegocioException("El lote " + lote.getCodigo() + " está \""
                    + lote.getEstado().getEtiqueta() + "\" y ya no admite registros de cosecha.");
        }
        if (form.getFecha().isBefore(lote.getFechaCreacion().toLocalDate())) {
            throw new ReglaNegocioException("La fecha de cosecha no puede ser anterior a la creación del lote.");
        }

        Cosecha cosecha = new Cosecha();
        cosecha.setIdLote(lote.getId());
        cosecha.setIdUsuario(usuario.getId());
        cosecha.setFecha(form.getFecha());
        cosecha.setTurno(form.getTurno());
        cosecha.setKgCosechados(kg.setScale(2, java.math.RoundingMode.UNNECESSARY));
        cosecha.setObservaciones(StringUtils.trimToNull(form.getObservaciones()));
        cosecha.setFechaRegistro(LocalDateTime.now(reloj));

        return transacciones.enTransaccion(() -> {
            cosecha.setId(cosechaDAO.insertar(cosecha));
            if (lote.getEstado() == EstadoLote.REGISTRADO) {
                loteService.cambiarEstado(lote.getId(), EstadoLote.EN_COSECHA, usuario, "Primera cosecha registrada");
            }
            auditoria.registrar(usuario.getId(), Accion.CREAR, "cosecha", cosecha.getId(),
                    String.format("%s: %s kg (%s)", lote.getCodigo(), cosecha.getKgCosechados().toPlainString(),
                            cosecha.getTurno().getEtiqueta()), null);
            LOG.info("Cosecha {} registrada para el lote {}", cosecha.getId(), lote.getCodigo());
            return cosecha;
        });
    }

    @Override
    public List<CosechaDetalle> listarPorLote(int idLote) {
        return cosechaDAO.listarPorLote(idLote);
    }

    @Override
    public List<CosechaDetalle> listarRecientes(int limite) {
        return cosechaDAO.listarRecientes(Math.max(1, Math.min(limite, 100)));
    }
}
