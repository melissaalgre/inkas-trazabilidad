package pe.inkasberries.trazabilidad.service;

import java.util.function.Supplier;

/**
 * Abstracción de transacciones (Inversión de Dependencias): los servicios no
 * conocen JDBC. En pruebas se reemplaza por una implementación que solo
 * ejecuta la operación.
 */
public interface GestorTransacciones {

    /**
     * Ejecuta la operación de forma atómica: si lanza una excepción, se revierte todo.
     *
     * @param operacion trabajo a ejecutar
     * @param <T>       tipo de resultado
     * @return resultado de la operación
     */
    <T> T enTransaccion(Supplier<T> operacion);

    /** Variante sin valor de retorno. */
    default void enTransaccion(Runnable operacion) {
        enTransaccion(() -> {
            operacion.run();
            return null;
        });
    }
}
