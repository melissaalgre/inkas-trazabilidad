package pe.inkasberries.trazabilidad.monitoreo;

/** Verifica la base de datos y el pool de conexiones (abstracción para poder probar sin MySQL). */
public interface SaludBaseDatos {

    /** Llena en {@code destino} si la BD responde, su latencia y el estado del pool. */
    void verificar(EstadoSalud destino);
}
