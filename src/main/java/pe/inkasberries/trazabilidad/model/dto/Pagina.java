package pe.inkasberries.trazabilidad.model.dto;

import com.google.common.collect.ImmutableList;

import java.util.List;

/**
 * Resultado paginado genérico (rendimiento: no se cargan todos los registros).
 *
 * @param <T> tipo de elemento
 */
public class Pagina<T> {

    private final List<T> elementos;
    private final int numero;
    private final int tamanio;
    private final int total;

    public Pagina(List<T> elementos, int numero, int tamanio, int total) {
        this.elementos = ImmutableList.copyOf(elementos);
        this.numero = numero;
        this.tamanio = tamanio;
        this.total = total;
    }

    public List<T> getElementos() { return elementos; }

    public int getNumero() { return numero; }

    public int getTamanio() { return tamanio; }

    public int getTotal() { return total; }

    public int getTotalPaginas() {
        return total == 0 ? 1 : (int) Math.ceil((double) total / tamanio);
    }

    /** @return índice (base 1) del primer elemento mostrado. */
    public int getDesde() {
        return total == 0 ? 0 : (numero - 1) * tamanio + 1;
    }

    /** @return índice (base 1) del último elemento mostrado. */
    public int getHasta() {
        return Math.min(numero * tamanio, total);
    }

    public boolean isTieneAnterior() { return numero > 1; }

    public boolean isTieneSiguiente() { return numero < getTotalPaginas(); }
}
