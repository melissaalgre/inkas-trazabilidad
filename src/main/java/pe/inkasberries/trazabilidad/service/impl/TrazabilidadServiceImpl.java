package pe.inkasberries.trazabilidad.service.impl;

import org.apache.commons.lang3.StringUtils;
import pe.inkasberries.trazabilidad.exception.ValidacionException;
import pe.inkasberries.trazabilidad.model.dto.LoteResumen;
import pe.inkasberries.trazabilidad.model.dto.TrazabilidadVista;
import pe.inkasberries.trazabilidad.service.CalidadService;
import pe.inkasberries.trazabilidad.service.CosechaService;
import pe.inkasberries.trazabilidad.service.LoteService;
import pe.inkasberries.trazabilidad.service.PackingService;
import pe.inkasberries.trazabilidad.service.RecepcionService;
import pe.inkasberries.trazabilidad.service.TrazabilidadService;

import java.util.regex.Pattern;

/** Reúne en una sola vista todas las etapas de un lote (del campo al empaque). */
public class TrazabilidadServiceImpl implements TrazabilidadService {

    static final Pattern FORMATO_CODIGO = Pattern.compile("LO-\\d{4}-\\d{3,6}");

    private final LoteService loteService;
    private final CosechaService cosechaService;
    private final RecepcionService recepcionService;
    private final CalidadService calidadService;
    private final PackingService packingService;

    public TrazabilidadServiceImpl(LoteService loteService, CosechaService cosechaService,
                                   RecepcionService recepcionService, CalidadService calidadService,
                                   PackingService packingService) {
        this.loteService = loteService;
        this.cosechaService = cosechaService;
        this.recepcionService = recepcionService;
        this.calidadService = calidadService;
        this.packingService = packingService;
    }

    @Override
    public TrazabilidadVista porCodigo(String codigo) {
        String normalizado = StringUtils.upperCase(StringUtils.deleteWhitespace(StringUtils.defaultString(codigo)));
        if (!FORMATO_CODIGO.matcher(normalizado).matches()) {
            throw new ValidacionException("Ingrese un código de lote válido, por ejemplo LO-2026-001.");
        }
        return construir(loteService.obtenerResumenPorCodigo(normalizado));
    }

    @Override
    public TrazabilidadVista porId(int idLote) {
        return construir(loteService.obtenerResumen(idLote));
    }

    private TrazabilidadVista construir(LoteResumen lote) {
        int id = lote.getId();
        return new TrazabilidadVista(lote, cosechaService.listarPorLote(id), recepcionService.listarPorLote(id),
                calidadService.listarPorLote(id), packingService.listarPorLote(id), loteService.historial(id));
    }
}
