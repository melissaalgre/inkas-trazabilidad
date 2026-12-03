package pe.inkasberries.trazabilidad.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/** Procesamiento y empaque de un lote aprobado (tabla {@code packing}, RF-11 / RF-12). */
public class Packing {

    /** Presentaciones comerciales admitidas. */
    public static final java.util.List<String> PRESENTACIONES = java.util.List.of(
            "Clamshell 125 g", "Clamshell 170 g", "Clamshell 6 oz", "Clamshell 18 oz", "Granel 2.5 kg");

    private int id;
    private int idLote;
    private int idUsuario;
    private LocalDate fecha;
    private BigDecimal kgProcesados;
    private BigDecimal kgEmpacados;
    private String presentacion;
    private String observaciones;
    private String codigoLote;
    private String responsable;

    /** @return % de rendimiento del empaque = empacados / procesados × 100 */
    public BigDecimal getRendimiento() {
        if (kgProcesados == null || kgProcesados.signum() == 0 || kgEmpacados == null) {
            return BigDecimal.ZERO;
        }
        return kgEmpacados.multiply(BigDecimal.valueOf(100)).divide(kgProcesados, 1, RoundingMode.HALF_UP);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdLote() { return idLote; }
    public void setIdLote(int idLote) { this.idLote = idLote; }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }

    public BigDecimal getKgProcesados() { return kgProcesados; }
    public void setKgProcesados(BigDecimal kgProcesados) { this.kgProcesados = kgProcesados; }

    public BigDecimal getKgEmpacados() { return kgEmpacados; }
    public void setKgEmpacados(BigDecimal kgEmpacados) { this.kgEmpacados = kgEmpacados; }

    public String getPresentacion() { return presentacion; }
    public void setPresentacion(String presentacion) { this.presentacion = presentacion; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public String getCodigoLote() { return codigoLote; }
    public void setCodigoLote(String codigoLote) { this.codigoLote = codigoLote; }

    public String getResponsable() { return responsable; }
    public void setResponsable(String responsable) { this.responsable = responsable; }
}
