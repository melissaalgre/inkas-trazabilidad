package pe.inkasberries.trazabilidad.config;

import pe.inkasberries.trazabilidad.dao.IAuditoriaDAO;
import pe.inkasberries.trazabilidad.dao.ICatalogoDAO;
import pe.inkasberries.trazabilidad.dao.ICosechaDAO;
import pe.inkasberries.trazabilidad.dao.IHistorialEstadoDAO;
import pe.inkasberries.trazabilidad.dao.IIndicadorDAO;
import pe.inkasberries.trazabilidad.dao.ILoteDAO;
import pe.inkasberries.trazabilidad.dao.IUsuarioDAO;
import pe.inkasberries.trazabilidad.dao.jdbc.AuditoriaDAOJdbc;
import pe.inkasberries.trazabilidad.dao.jdbc.CatalogoDAOJdbc;
import pe.inkasberries.trazabilidad.dao.jdbc.CosechaDAOJdbc;
import pe.inkasberries.trazabilidad.dao.jdbc.HistorialEstadoDAOJdbc;
import pe.inkasberries.trazabilidad.dao.jdbc.IndicadorDAOJdbc;
import pe.inkasberries.trazabilidad.dao.jdbc.LoteDAOJdbc;
import pe.inkasberries.trazabilidad.dao.jdbc.UsuarioDAOJdbc;
import pe.inkasberries.trazabilidad.security.BCryptPasswordHasher;
import pe.inkasberries.trazabilidad.security.LimitadorIntentosGuava;
import pe.inkasberries.trazabilidad.service.AuditoriaService;
import pe.inkasberries.trazabilidad.service.AutenticacionService;
import pe.inkasberries.trazabilidad.service.CatalogoService;
import pe.inkasberries.trazabilidad.service.CosechaService;
import pe.inkasberries.trazabilidad.service.DashboardService;
import pe.inkasberries.trazabilidad.service.ExportadorLotes;
import pe.inkasberries.trazabilidad.service.GestorTransacciones;
import pe.inkasberries.trazabilidad.service.LoteService;
import pe.inkasberries.trazabilidad.service.impl.AuditoriaServiceImpl;
import pe.inkasberries.trazabilidad.service.impl.AutenticacionServiceImpl;
import pe.inkasberries.trazabilidad.service.impl.CatalogoServiceImpl;
import pe.inkasberries.trazabilidad.service.impl.CosechaServiceImpl;
import pe.inkasberries.trazabilidad.service.impl.DashboardServiceImpl;
import pe.inkasberries.trazabilidad.service.impl.ExportadorLotesExcel;
import pe.inkasberries.trazabilidad.service.impl.GeneradorCodigoLoteSecuencial;
import pe.inkasberries.trazabilidad.service.impl.LoteServiceImpl;

import pe.inkasberries.trazabilidad.dao.ICalidadDAO;
import pe.inkasberries.trazabilidad.dao.IPackingDAO;
import pe.inkasberries.trazabilidad.dao.IRecepcionDAO;
import pe.inkasberries.trazabilidad.dao.jdbc.CalidadDAOJdbc;
import pe.inkasberries.trazabilidad.dao.jdbc.PackingDAOJdbc;
import pe.inkasberries.trazabilidad.dao.jdbc.RecepcionDAOJdbc;
import pe.inkasberries.trazabilidad.monitoreo.MetricasAplicacion;
import pe.inkasberries.trazabilidad.monitoreo.SaludBaseDatosHikari;
import pe.inkasberries.trazabilidad.service.CalidadService;
import pe.inkasberries.trazabilidad.service.MonitoreoService;
import pe.inkasberries.trazabilidad.service.PackingService;
import pe.inkasberries.trazabilidad.service.RecepcionService;
import pe.inkasberries.trazabilidad.service.TrazabilidadService;
import pe.inkasberries.trazabilidad.service.impl.CalidadServiceImpl;
import pe.inkasberries.trazabilidad.service.impl.MonitoreoServiceImpl;
import pe.inkasberries.trazabilidad.service.impl.PackingServiceImpl;
import pe.inkasberries.trazabilidad.service.impl.RecepcionServiceImpl;
import pe.inkasberries.trazabilidad.service.impl.TrazabilidadServiceImpl;

import javax.sql.DataSource;
import java.time.Clock;
import java.time.Duration;

public final class AppContext {

    public static final String ATRIBUTO = AppContext.class.getName();

    private final AutenticacionService autenticacionService;
    private final AuditoriaService auditoriaService;
    private final CatalogoService catalogoService;
    private final LoteService loteService;
    private final CosechaService cosechaService;
    private final DashboardService dashboardService;
    private final ExportadorLotes exportadorLotes;
    private RecepcionService recepcionService;
    private CalidadService calidadService;
    private PackingService packingService;
    private TrazabilidadService trazabilidadService;
    private MonitoreoService monitoreoService;
    private MetricasAplicacion metricas;

    private AppContext(AutenticacionService autenticacionService, AuditoriaService auditoriaService,
                       CatalogoService catalogoService, LoteService loteService, CosechaService cosechaService,
                       DashboardService dashboardService, ExportadorLotes exportadorLotes) {
        this.autenticacionService = autenticacionService;
        this.auditoriaService = auditoriaService;
        this.catalogoService = catalogoService;
        this.loteService = loteService;
        this.cosechaService = cosechaService;
        this.dashboardService = dashboardService;
        this.exportadorLotes = exportadorLotes;
    }


    public static AppContext crear(DataSource dataSource, Clock reloj) {
        ProveedorConexion proveedor = new ProveedorConexion(dataSource);
        GestorTransacciones transacciones = new GestorTransaccionesJdbc(proveedor);

        // Capa DAO
        IUsuarioDAO usuarioDAO = new UsuarioDAOJdbc(proveedor);
        ICatalogoDAO catalogoDAO = new CatalogoDAOJdbc(proveedor);
        ILoteDAO loteDAO = new LoteDAOJdbc(proveedor);
        ICosechaDAO cosechaDAO = new CosechaDAOJdbc(proveedor);
        IHistorialEstadoDAO historialDAO = new HistorialEstadoDAOJdbc(proveedor);
        IAuditoriaDAO auditoriaDAO = new AuditoriaDAOJdbc(proveedor);
        IIndicadorDAO indicadorDAO = new IndicadorDAOJdbc(proveedor);

        // Capa de servicio
        AuditoriaService auditoria = new AuditoriaServiceImpl(auditoriaDAO, reloj);
        AutenticacionService autenticacion = new AutenticacionServiceImpl(usuarioDAO, new BCryptPasswordHasher(),
                new LimitadorIntentosGuava(5, Duration.ofMinutes(15)), auditoria);
        LoteService lotes = new LoteServiceImpl(loteDAO, catalogoDAO, historialDAO, auditoria,
                new GeneradorCodigoLoteSecuencial(loteDAO, reloj), transacciones, reloj);
        CosechaService cosechas = new CosechaServiceImpl(cosechaDAO, lotes, auditoria, transacciones, reloj);

        AppContext ctx = new AppContext(autenticacion, auditoria, new CatalogoServiceImpl(catalogoDAO), lotes, cosechas,
                new DashboardServiceImpl(indicadorDAO, historialDAO, reloj), new ExportadorLotesExcel(reloj));

        // Etapas del proceso: recepción, calidad y packing
        IRecepcionDAO recepcionDAO = new RecepcionDAOJdbc(proveedor);
        ICalidadDAO calidadDAO = new CalidadDAOJdbc(proveedor);
        IPackingDAO packingDAO = new PackingDAOJdbc(proveedor);
        ctx.recepcionService = new RecepcionServiceImpl(recepcionDAO, lotes, auditoria, transacciones, reloj);
        ctx.calidadService = new CalidadServiceImpl(calidadDAO, recepcionDAO, lotes, auditoria, transacciones, reloj);
        ctx.packingService = new PackingServiceImpl(packingDAO, calidadDAO, lotes, auditoria, transacciones, reloj);
        ctx.trazabilidadService = new TrazabilidadServiceImpl(lotes, cosechas, ctx.recepcionService,
                ctx.calidadService, ctx.packingService);

        // Monitoreo
        ctx.metricas = new MetricasAplicacion(reloj);
        ctx.monitoreoService = new MonitoreoServiceImpl(ctx.metricas, new SaludBaseDatosHikari(dataSource),
                auditoriaDAO, reloj);
        return ctx;
    }

    public AutenticacionService getAutenticacionService() { return autenticacionService; }

    public AuditoriaService getAuditoriaService() { return auditoriaService; }

    public CatalogoService getCatalogoService() { return catalogoService; }

    public LoteService getLoteService() { return loteService; }

    public CosechaService getCosechaService() { return cosechaService; }

    public DashboardService getDashboardService() { return dashboardService; }

    public ExportadorLotes getExportadorLotes() { return exportadorLotes; }

    public RecepcionService getRecepcionService() { return recepcionService; }

    public CalidadService getCalidadService() { return calidadService; }

    public PackingService getPackingService() { return packingService; }

    public TrazabilidadService getTrazabilidadService() { return trazabilidadService; }

    public MonitoreoService getMonitoreoService() { return monitoreoService; }

    public MetricasAplicacion getMetricas() { return metricas; }
}
