package pe.inkasberries.trazabilidad.model.dto;

import org.apache.commons.lang3.StringUtils;
import pe.inkasberries.trazabilidad.model.EstadoLote;

/**
 * Criterios de búsqueda de lotes (RF-16): texto libre (código o variedad),
 * fundo, estado y paginación.
 */
public class FiltroLote {

    public static final int TAMANIO_PAGINA_POR_DEFECTO = 8;
    private static final int LARGO_MAXIMO_TEXTO = 40;

    private final String texto;
    private final Integer idFundo;
    private final EstadoLote estado;
    private final int pagina;
    private final int tamanio;

    public FiltroLote(String texto, Integer idFundo, EstadoLote estado, int pagina, int tamanio) {
        // Normaliza la entrada: sin espacios extremos y con un largo máximo (RNF-04).
        this.texto = StringUtils.truncate(StringUtils.trimToNull(texto), LARGO_MAXIMO_TEXTO);
        this.idFundo = (idFundo != null && idFundo > 0) ? idFundo : null;
        this.estado = estado;
        this.pagina = Math.max(1, pagina);
        this.tamanio = tamanio <= 0 ? TAMANIO_PAGINA_POR_DEFECTO : Math.min(tamanio, 100);
    }

    /** @return filtro sin criterios, primera página. */
    public static FiltroLote todos() {
        return new FiltroLote(null, null, null, 1, TAMANIO_PAGINA_POR_DEFECTO);
    }

    public String getTexto() { return texto; }

    public Integer getIdFundo() { return idFundo; }

    public EstadoLote getEstado() { return estado; }

    public int getPagina() { return pagina; }

    public int getTamanio() { return tamanio; }

    public int getOffset() { return (pagina - 1) * tamanio; }

    /** @return copia del filtro sin paginación (para reportes). */
    public FiltroLote sinPaginacion() {
        return new FiltroLote(texto, idFundo, estado, 1, 100);
    }
}
