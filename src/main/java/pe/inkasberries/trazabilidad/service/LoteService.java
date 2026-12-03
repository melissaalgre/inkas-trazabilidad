package pe.inkasberries.trazabilidad.service;

import pe.inkasberries.trazabilidad.model.EstadoLote;
import pe.inkasberries.trazabilidad.model.HistorialEstado;
import pe.inkasberries.trazabilidad.model.Lote;
import pe.inkasberries.trazabilidad.model.dto.FiltroLote;
import pe.inkasberries.trazabilidad.model.dto.LoteForm;
import pe.inkasberries.trazabilidad.model.dto.LoteResumen;
import pe.inkasberries.trazabilidad.model.dto.Pagina;
import pe.inkasberries.trazabilidad.model.dto.UsuarioSesion;

import java.util.List;

/** Caso de uso CU-03: gestionar lotes (RF-05, RF-06, RF-13, RF-14, RF-16). */
public interface LoteService {

    Pagina<LoteResumen> buscar(FiltroLote filtro);

    List<LoteResumen> listarParaExportar(FiltroLote filtro);

    /** @throws pe.inkasberries.trazabilidad.exception.RecursoNoEncontradoException si no existe */
    LoteResumen obtenerResumen(int idLote);

    /** @throws pe.inkasberries.trazabilidad.exception.RecursoNoEncontradoException si no existe */
    Lote obtener(int idLote);

    /** Crea el lote con código único autogenerado y estado REGISTRADO. */
    Lote crear(LoteForm form, UsuarioSesion usuario);

    /** Edita los datos de origen; solo permitido mientras el lote está REGISTRADO. */
    void actualizar(int idLote, LoteForm form, UsuarioSesion usuario);

    /** Cambia el estado validando la máquina de estados y deja historial + auditoría. */
    void cambiarEstado(int idLote, EstadoLote nuevoEstado, UsuarioSesion usuario, String comentario);

    /** @return línea de tiempo de estados del lote (RF-15). */
    List<HistorialEstado> historial(int idLote);

    /** @return lotes en los que aún se puede registrar cosecha. */
    List<LoteResumen> listarDisponiblesParaCosecha();

    /** @return lotes cuyo estado está en el conjunto (para los formularios de cada etapa). */
    List<LoteResumen> listarPorEstados(java.util.Set<EstadoLote> estados);

    /** @throws pe.inkasberries.trazabilidad.exception.RecursoNoEncontradoException si no existe */
    LoteResumen obtenerResumenPorCodigo(String codigo);
}
