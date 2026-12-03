package pe.inkasberries.trazabilidad.service.impl;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import pe.inkasberries.trazabilidad.model.dto.LoteResumen;
import pe.inkasberries.trazabilidad.service.ExportadorLotes;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Exporta el reporte de lotes a Excel (.xlsx) con Apache POI. */
public class ExportadorLotesExcel implements ExportadorLotes {

    static final String[] COLUMNAS = {
            "Código", "Fundo", "Campo", "Variedad", "Campaña", "Fecha creación",
            "Kg cosechados", "Estado", "Responsable"
    };
    private static final int[] ANCHOS = {14, 18, 12, 14, 10, 18, 15, 13, 20};
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final Clock reloj;

    public ExportadorLotesExcel(Clock reloj) {
        this.reloj = reloj;
    }

    @Override
    public void exportar(List<LoteResumen> lotes, OutputStream salida) throws IOException {
        try (Workbook libro = new XSSFWorkbook()) {
            Sheet hoja = libro.createSheet("Lotes");
            CellStyle titulo = estiloTitulo(libro);
            CellStyle encabezado = estiloEncabezado(libro);
            CellStyle numero = libro.createCellStyle();
            numero.setDataFormat(libro.createDataFormat().getFormat("#,##0.00"));
            CellStyle negritaNumero = libro.createCellStyle();
            negritaNumero.cloneStyleFrom(numero);
            Font negrita = libro.createFont();
            negrita.setBold(true);
            negritaNumero.setFont(negrita);

            // Título y fecha de generación
            Row r0 = hoja.createRow(0);
            celda(r0, 0, "Inka's Berries - Reporte de lotes", titulo);
            hoja.addMergedRegion(new CellRangeAddress(0, 0, 0, COLUMNAS.length - 1));
            Row r1 = hoja.createRow(1);
            celda(r1, 0, "Generado: " + LocalDateTime.now(reloj).format(FORMATO_FECHA)
                    + "   |   Total de lotes: " + lotes.size(), null);

            // Encabezados
            int filaEnc = 3;
            Row enc = hoja.createRow(filaEnc);
            for (int i = 0; i < COLUMNAS.length; i++) {
                celda(enc, i, COLUMNAS[i], encabezado);
                hoja.setColumnWidth(i, ANCHOS[i] * 256);
            }

            // Datos
            int fila = filaEnc + 1;
            BigDecimal totalKg = BigDecimal.ZERO;
            for (LoteResumen l : lotes) {
                Row r = hoja.createRow(fila++);
                celda(r, 0, l.getCodigo(), null);
                celda(r, 1, l.getFundo(), null);
                celda(r, 2, l.getCampo(), null);
                celda(r, 3, l.getVariedad(), null);
                celda(r, 4, l.getCampana(), null);
                celda(r, 5, l.getFechaCreacion() == null ? "" : l.getFechaCreacion().format(FORMATO_FECHA), null);
                Cell kg = r.createCell(6);
                kg.setCellValue(l.getKgCosechados().doubleValue());
                kg.setCellStyle(numero);
                celda(r, 7, l.getEstado() == null ? "" : l.getEstado().getEtiqueta(), null);
                celda(r, 8, l.getResponsable(), null);
                totalKg = totalKg.add(l.getKgCosechados());
            }

            // Total
            Row tot = hoja.createRow(fila);
            Cell etiqueta = tot.createCell(5);
            etiqueta.setCellValue("TOTAL");
            CellStyle estiloTotal = libro.createCellStyle();
            estiloTotal.setFont(negrita);
            etiqueta.setCellStyle(estiloTotal);
            Cell total = tot.createCell(6);
            total.setCellValue(totalKg.doubleValue());
            total.setCellStyle(negritaNumero);

            hoja.createFreezePane(0, filaEnc + 1);
            if (!lotes.isEmpty()) {
                hoja.setAutoFilter(new CellRangeAddress(filaEnc, fila - 1, 0, COLUMNAS.length - 1));
            }
            libro.write(salida);
        }
    }

    @Override
    public String tipoContenido() {
        return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    }

    @Override
    public String extension() {
        return "xlsx";
    }

    private static void celda(Row fila, int col, String valor, CellStyle estilo) {
        Cell c = fila.createCell(col);
        c.setCellValue(valor == null ? "" : valor);
        if (estilo != null) {
            c.setCellStyle(estilo);
        }
    }

    private static CellStyle estiloTitulo(Workbook libro) {
        Font f = libro.createFont();
        f.setBold(true);
        f.setFontHeightInPoints((short) 14);
        f.setColor(IndexedColors.INDIGO.getIndex());
        CellStyle s = libro.createCellStyle();
        s.setFont(f);
        return s;
    }

    private static CellStyle estiloEncabezado(Workbook libro) {
        Font f = libro.createFont();
        f.setBold(true);
        f.setColor(IndexedColors.WHITE.getIndex());
        CellStyle s = libro.createCellStyle();
        s.setFont(f);
        s.setFillForegroundColor(IndexedColors.INDIGO.getIndex());
        s.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        s.setBorderBottom(BorderStyle.THIN);
        return s;
    }
}
