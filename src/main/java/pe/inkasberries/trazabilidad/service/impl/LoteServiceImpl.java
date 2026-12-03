package pe.inkasberries.trazabilidad.service.impl;

import com.google.common.base.Preconditions;
import com.google.common.collect.Sets;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pe.inkasberries.trazabilidad.dao.ICatalogoDAO;
import pe.inkasberries.trazabilidad.dao.IHistorialEstadoDAO;
import pe.inkasberries.trazabilidad.dao.ILoteDAO;
import pe.inkasberries.trazabilidad.exception.CodigoDuplicadoException;
import pe.inkasberries.trazabilidad.exception.RecursoNoEncontradoException;
import pe.inkasberries.trazabilidad.exception.ReglaNegocioException;
import pe.inkasberries.trazabilidad.model.Auditoria.Accion;
import pe.inkasberries.trazabilidad.model.EstadoLote;
import pe.inkasberries.trazabilidad.model.HistorialEstado;
import pe.inkasberries.trazabilidad.model.Lote;
import pe.inkasberries.trazabilidad.model.dto.FiltroLote;
import pe.inkasberries.trazabilidad.model.dto.LoteForm;
import pe.inkasberries.trazabilidad.model.dto.LoteResumen;
import pe.inkasberries.trazabilidad.model.dto.Pagina;
import pe.inkasberries.trazabilidad.model.dto.UsuarioSesion;
import pe.inkasberries.trazabilidad.service.AuditoriaService;
import pe.inkasberries.trazabilidad.service.GeneradorCodigoLote;
import pe.inkasberries.trazabilidad.service.GestorTransacciones;
import pe.inkasberries.trazabilidad.service.LoteService;
import pe.inkasberries.trazabilidad.util.Validador;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Reglas de negocio de los lotes. Depende solo de abstracciones (DAO,
 * auditoría, transacciones y generador de código): Inversión de Dependencias.
 */
public class LoteServiceImpl implements LoteService {

    private static final Logger LOG = LoggerFactory.getLogger(LoteServiceImpl.class);
    private static final int MAX_REINTENTOS_CODIGO = 3;
    private static final int LARGO_OBSERVACIONES = 500;

    private final ILoteDAO loteDAO;
    private final ICatalogoDAO catalogoDAO;
    private final IHistorialEstadoDAO historialDAO;
    private final AuditoriaService auditoria;
    private final GeneradorCodigoLote generadorCodigo;
    private final GestorTransacciones transacciones;
    private final Clock reloj;

    public LoteServiceImpl(ILoteDAO loteDAO, ICatalogoDAO catalogoDAO, IHistorialEstadoDAO historialDAO,
                           AuditoriaService auditoria, GeneradorCodigoLote generadorCodigo,
                           GestorTransacciones transacciones, Clock reloj) {
        this.loteDAO = loteDAO;
        this.catalogoDAO = catalogoDAO;
        this.historialDAO = historialDAO;
        this.auditoria = auditoria;
        this.generadorCodigo = generadorCodigo;
        this.transacciones = transacciones;
        this.reloj = reloj;
    }

    @Override
    public Pagina<LoteResumen> buscar(FiltroLote filtro) {
        return loteDAO.buscar(filtro == null ? FiltroLote.todos() : filtro);
    }

    @Override
    public List<LoteResumen> listarParaExportar(FiltroLote filtro) {
        return loteDAO.listar(filtro == null ? FiltroLote.todos() : filtro.sinPaginacion());
    }

    @Override
    public LoteResumen obtenerResumen(int idLote) {
        return loteDAO.buscarResumenPorId(idLote)
                .orElseThrow(() -> new RecursoNoEncontradoException("El lote solicitado no existe."));
    }

    @Override
    public Lote obtener(int idLote) {
        return loteDAO.buscarPorId(idLote)
                .orElseThrow(() -> new RecursoNoEncontradoException("El lote solicitado no existe."));
    }

    @Override
    public Lote crear(LoteForm form, UsuarioSesion usuario) {
        Preconditions.checkNotNull(usuario, "usuario");
        validar(form);

        Lote lote = new Lote();
        lote.setIdCampo(form.getIdCampo());
        lote.setIdVariedad(form.getIdVariedad());
        lote.setIdCampana(form.getIdCampana());
        lote.setIdResponsable(usuario.getId());
        lote.setEstado(EstadoLote.REGISTRADO);
        lote.setFechaCreacion(LocalDateTime.now(reloj));
        lote.setObservaciones(StringUtils.trimToNull(form.getObservaciones()));

        return transacciones.enTransaccion(() -> {
            insertarConCodigoUnico(lote);
            historialDAO.registrar(new HistorialEstado(lote.getId(), usuario.getId(), null,
                    EstadoLote.REGISTRADO, lote.getFechaCreacion(), "Lote creado"));
            auditoria.registrar(usuario.getId(), Accion.CREAR, "lote", lote.getId(),
                    "Se creó el lote " + lote.getCodigo(), null);
            LOG.info("Lote {} creado por el usuario {}", lote.getCodigo(), usuario.getId());
            return lote;
        });
    }

    /** Si dos usuarios crean un lote a la vez, el UNIQUE de la BD lo detecta y se reintenta. */
    private void insertarConCodigoUnico(Lote lote) {
        for (int intento = 1; ; intento++) {
            lote.setCodigo(generadorCodigo.siguiente());
            try {
                lote.setId(loteDAO.insertar(lote));
                return;
            } catch (CodigoDuplicadoException e) {
                LOG.warn("Código {} duplicado (intento {})", lote.getCodigo(), intento);
                if (intento >= MAX_REINTENTOS_CODIGO) {
                    throw new ReglaNegocioException("No se pudo generar un código de lote único. Intente nuevamente.");
                }
            }
        }
    }

    @Override
    public void actualizar(int idLote, LoteForm form, UsuarioSesion usuario) {
        Lote lote = obtener(idLote);
        if (!lote.getEstado().permiteEdicion()) {
            throw new ReglaNegocioException("El lote " + lote.getCodigo() + " ya inició su proceso ("
                    + lote.getEstado().getEtiqueta() + ") y sus datos de origen no pueden modificarse.");
        }
        validar(form);

        lote.setIdCampo(form.getIdCampo());
        lote.setIdVariedad(form.getIdVariedad());
        lote.setIdCampana(form.getIdCampana());
        lote.setObservaciones(StringUtils.trimToNull(form.getObservaciones()));

        transacciones.enTransaccion(() -> {
            loteDAO.actualizar(lote);
            auditoria.registrar(usuario.getId(), Accion.ACTUALIZAR, "lote", lote.getId(),
                    "Se actualizaron los datos del lote " + lote.getCodigo(), null);
        });
    }

    @Override
    public void cambiarEstado(int idLote, EstadoLote nuevoEstado, UsuarioSesion usuario, String comentario) {
        Preconditions.checkNotNull(nuevoEstado, "nuevoEstado");
        Lote lote = obtener(idLote);
        EstadoLote actual = lote.getEstado();
        if (!actual.puedeTransicionarA(nuevoEstado)) {
            throw new ReglaNegocioException(String.format("El lote %s no puede pasar de \"%s\" a \"%s\".",
                    lote.getCodigo(), actual.getEtiqueta(), nuevoEstado.getEtiqueta()));
        }
        transacciones.enTransaccion(() -> {
            loteDAO.actualizarEstado(idLote, nuevoEstado);
            historialDAO.registrar(new HistorialEstado(idLote, usuario.getId(), actual, nuevoEstado,
                    LocalDateTime.now(reloj), StringUtils.abbreviate(StringUtils.trimToNull(comentario), 300)));
            auditoria.registrar(usuario.getId(), Accion.CAMBIO_ESTADO, "lote", idLote,
                    lote.getCodigo() + ": " + actual.name() + " -> " + nuevoEstado.name(), null);
        });
    }

    @Override
    public List<HistorialEstado> historial(int idLote) {
        return historialDAO.listarPorLote(idLote);
    }

    @Override
    public List<LoteResumen> listarDisponiblesParaCosecha() {
        return loteDAO.listarPorEstados(Sets.immutableEnumSet(EstadoLote.REGISTRADO, EstadoLote.EN_COSECHA));
    }

    @Override
    public List<LoteResumen> listarPorEstados(java.util.Set<EstadoLote> estados) {
        return loteDAO.listarPorEstados(estados);
    }

    @Override
    public LoteResumen obtenerResumenPorCodigo(String codigo) {
        return loteDAO.buscarResumenPorCodigo(codigo)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un lote con el código " + codigo + "."));
    }

    /** RF-06 / RF-21: datos obligatorios y existencia de los maestros. */
    private void validar(LoteForm form) {
        Preconditions.checkNotNull(form, "form");
        Validador v = new Validador()
                .requerido(form.getIdCampo(), "Seleccione el fundo / campo de origen.")
                .requerido(form.getIdVariedad(), "Seleccione la variedad.")
                .requerido(form.getIdCampana(), "Seleccione la campaña.")
                .largoMaximo(form.getObservaciones(), LARGO_OBSERVACIONES, "Las observaciones");
        v.validar();

        new Validador()
                .condicion(catalogoDAO.existeCampoActivo(form.getIdCampo()), "El campo seleccionado no existe o está inactivo.")
                .condicion(catalogoDAO.existeVariedadActiva(form.getIdVariedad()), "La variedad seleccionada no existe o está inactiva.")
                .condicion(catalogoDAO.existeCampanaActiva(form.getIdCampana()), "La campaña seleccionada no existe o está inactiva.")
                .validar();
    }
}
