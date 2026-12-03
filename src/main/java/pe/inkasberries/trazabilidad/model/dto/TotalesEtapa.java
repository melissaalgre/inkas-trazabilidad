package pe.inkasberries.trazabilidad.model.dto;

import java.math.BigDecimal;

/** Kilos acumulados por etapa del proceso (para el gráfico "Producción por etapa"). */
public class TotalesEtapa {

    private final BigDecimal kgCosechados;
    private final BigDecimal kgRecibidos;
    private final BigDecimal kgAprobados;
    private final BigDecimal kgEmpacados;

    public TotalesEtapa(BigDecimal kgCosechados, BigDecimal kgRecibidos,
                        BigDecimal kgAprobados, BigDecimal kgEmpacados) {
        this.kgCosechados = cero(kgCosechados);
        this.kgRecibidos = cero(kgRecibidos);
        this.kgAprobados = cero(kgAprobados);
        this.kgEmpacados = cero(kgEmpacados);
    }

    private static BigDecimal cero(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }

    public BigDecimal getKgCosechados() { return kgCosechados; }

    public BigDecimal getKgRecibidos() { return kgRecibidos; }

    public BigDecimal getKgAprobados() { return kgAprobados; }

    public BigDecimal getKgEmpacados() { return kgEmpacados; }
}
