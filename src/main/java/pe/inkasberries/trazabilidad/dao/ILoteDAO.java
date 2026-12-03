package pe.inkasberries.trazabilidad.dao;

import pe.inkasberries.trazabilidad.model.EstadoLote;
import pe.inkasberries.trazabilidad.model.Lote;
import pe.inkasberries.trazabilidad.model.dto.FiltroLote;
import pe.inkasberries.trazabilidad.model.dto.LoteResumen;
import pe.inkasberries.trazabilidad.model.dto.Pagina;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/** Operaciones de persistencia de la entidad {@link Lote}. */
public interface ILoteDAO {

    /**
     * Inserta el lote y devuelve su id generado.
     *
     * @throws pe.inkasberries.trazabilidad.exception.CodigoDuplicadoException si el código ya existe
     */
    int insertar(Lote lote);

    /** Actualiza campo, variedad, campaña y observaciones. */
    void actualizar(Lote lote);

    void actualizarEstado(int idLote, EstadoLote estado);

    Optional<Lote> buscarPorId(int idLote);

    Optional<LoteResumen> buscarResumenPorId(int idLote);

    /** @return el lote con ese código exacto (búsqueda de trazabilidad) */
    Optional<LoteResumen> buscarResumenPorCodigo(String codigo);

    /** @return el mayor código que empieza con el prefijo (ej. "LO-2026-"), si existe. */
    Optional<String> ultimoCodigoConPrefijo(String prefijo);

    /** Búsqueda paginada con filtros (RF-16). */
    Pagina<LoteResumen> buscar(FiltroLote filtro);

    /** Todos los resultados del filtro, sin paginar (para exportar). */
    List<LoteResumen> listar(FiltroLote filtro);

    /** @return lotes cuyo estado está en el conjunto (ej. disponibles para cosecha). */
    List<LoteResumen> listarPorEstados(Set<EstadoLote> estados);
}
