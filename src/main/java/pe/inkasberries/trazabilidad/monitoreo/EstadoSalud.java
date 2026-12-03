package pe.inkasberries.trazabilidad.monitoreo;

import com.google.common.collect.ImmutableList;

import java.util.List;
import java.util.Map;

/** Fotografía del estado de salud y rendimiento de la aplicación (pantalla Monitoreo y /health). */
public class EstadoSalud {

    /** UP = todo bien; DEGRADADO = funciona pero hay alertas; DOWN = base de datos caída. */
    public enum Estado { UP, DEGRADADO, DOWN }

    private Estado estado;
    private boolean baseDatosArriba;
    private long latenciaBaseDatosMs;
    private int conexionesActivas;
    private int conexionesInactivas;
    private int conexionesTotales;
    private int conexionesMaximas;
    private int hilosEsperando;
    private long memoriaUsadaMb;
    private long memoriaMaximaMb;
    private int hilosJvm;
    private int procesadores;
    private String tiempoActivo;
    private int loginsFallidosUltimaHora;
    private MetricasAplicacion.Contador totales;
    private Map<String, MetricasAplicacion.Contador> porModulo;
    private List<String> alertas = ImmutableList.of();

    public int getPorcentajeMemoria() {
        return memoriaMaximaMb == 0 ? 0 : (int) (memoriaUsadaMb * 100 / memoriaMaximaMb);
    }

    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }
    public boolean isBaseDatosArriba() { return baseDatosArriba; }
    public void setBaseDatosArriba(boolean v) { this.baseDatosArriba = v; }
    public long getLatenciaBaseDatosMs() { return latenciaBaseDatosMs; }
    public void setLatenciaBaseDatosMs(long v) { this.latenciaBaseDatosMs = v; }
    public int getConexionesActivas() { return conexionesActivas; }
    public void setConexionesActivas(int v) { this.conexionesActivas = v; }
    public int getConexionesInactivas() { return conexionesInactivas; }
    public void setConexionesInactivas(int v) { this.conexionesInactivas = v; }
    public int getConexionesTotales() { return conexionesTotales; }
    public void setConexionesTotales(int v) { this.conexionesTotales = v; }
    public int getConexionesMaximas() { return conexionesMaximas; }
    public void setConexionesMaximas(int v) { this.conexionesMaximas = v; }
    public int getHilosEsperando() { return hilosEsperando; }
    public void setHilosEsperando(int v) { this.hilosEsperando = v; }
    public long getMemoriaUsadaMb() { return memoriaUsadaMb; }
    public void setMemoriaUsadaMb(long v) { this.memoriaUsadaMb = v; }
    public long getMemoriaMaximaMb() { return memoriaMaximaMb; }
    public void setMemoriaMaximaMb(long v) { this.memoriaMaximaMb = v; }
    public int getHilosJvm() { return hilosJvm; }
    public void setHilosJvm(int v) { this.hilosJvm = v; }
    public int getProcesadores() { return procesadores; }
    public void setProcesadores(int v) { this.procesadores = v; }
    public String getTiempoActivo() { return tiempoActivo; }
    public void setTiempoActivo(String v) { this.tiempoActivo = v; }
    public int getLoginsFallidosUltimaHora() { return loginsFallidosUltimaHora; }
    public void setLoginsFallidosUltimaHora(int v) { this.loginsFallidosUltimaHora = v; }
    public MetricasAplicacion.Contador getTotales() { return totales; }
    public void setTotales(MetricasAplicacion.Contador v) { this.totales = v; }
    public Map<String, MetricasAplicacion.Contador> getPorModulo() { return porModulo; }
    public void setPorModulo(Map<String, MetricasAplicacion.Contador> v) { this.porModulo = v; }
    public List<String> getAlertas() { return alertas; }
    public void setAlertas(List<String> v) { this.alertas = ImmutableList.copyOf(v); }
}
