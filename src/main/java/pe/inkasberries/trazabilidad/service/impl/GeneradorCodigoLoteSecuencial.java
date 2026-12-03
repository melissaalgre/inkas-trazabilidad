package pe.inkasberries.trazabilidad.service.impl;

import com.google.common.base.Strings;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import pe.inkasberries.trazabilidad.dao.ILoteDAO;
import pe.inkasberries.trazabilidad.service.GeneradorCodigoLote;

import java.time.Clock;
import java.time.LocalDate;

/**
 * Genera códigos con el formato {@code LO-<año>-<correlativo de 3 dígitos>},
 * por ejemplo {@code LO-2026-001}. El correlativo se reinicia cada año.
 */
public class GeneradorCodigoLoteSecuencial implements GeneradorCodigoLote {

    static final String PREFIJO = "LO-";

    private final ILoteDAO loteDAO;
    private final Clock reloj;

    public GeneradorCodigoLoteSecuencial(ILoteDAO loteDAO, Clock reloj) {
        this.loteDAO = loteDAO;
        this.reloj = reloj;
    }

    @Override
    public String siguiente() {
        String prefijoAnio = PREFIJO + LocalDate.now(reloj).getYear() + "-";
        int ultimo = loteDAO.ultimoCodigoConPrefijo(prefijoAnio)
                .map(codigo -> NumberUtils.toInt(StringUtils.substringAfterLast(codigo, "-"), 0))
                .orElse(0);
        return prefijoAnio + Strings.padStart(String.valueOf(ultimo + 1), 3, '0');
    }
}
