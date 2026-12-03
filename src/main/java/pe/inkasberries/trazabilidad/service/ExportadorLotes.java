package pe.inkasberries.trazabilidad.service;

import pe.inkasberries.trazabilidad.model.dto.LoteResumen;

import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

/**
 * Exporta un listado de lotes a un formato descargable (RF-19). Es una
 * interfaz para poder agregar PDF o CSV sin modificar el controlador (OCP).
 */
public interface ExportadorLotes {

    void exportar(List<LoteResumen> lotes, OutputStream salida) throws IOException;

    /** @return tipo MIME del archivo generado */
    String tipoContenido();

    /** @return extensión sin punto (ej. "xlsx") */
    String extension();
}
