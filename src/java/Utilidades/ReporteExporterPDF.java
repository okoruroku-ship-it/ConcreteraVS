package Utilidades;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

import java.io.OutputStream;
import java.util.List;
import java.util.Map;

public class ReporteExporterPDF {
    private static final String EMPRESA_BLOQUE =
            "SASVK S.A DE C.V\n"
            + "RFC:\n"
            + "DIRECCION:\n"
            + "TEL:\n"
            + "CORREO SASVK@SASVK.COM";

    /**
     * Exporta una tabla dinÃƒÂ¡mica a PDF.
     * @param datos Lista de filas, donde cada fila es un Map con columnas dinÃƒÂ¡micas.
     * @param out OutputStream al que se escribe el PDF.
     */
    public void exportarTablaGenerica(List<Map<String, Object>> datos, OutputStream out) {
        Document document = new Document(PageSize.A4.rotate(), 36, 36, 54, 36); // pÃƒÂ¡gina horizontal
        try {
            PdfWriter.getInstance(document, out);
            document.open();

            // TÃƒÂ­tulo
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Paragraph title = new Paragraph("Reporte Generado", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(10f);
            document.add(title);

            Font companyFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
            Paragraph company = new Paragraph(EMPRESA_BLOQUE, companyFont);
            company.setAlignment(Element.ALIGN_LEFT);
            company.setSpacingAfter(16f);
            document.add(company);

            // ValidaciÃƒÂ³n de datos
            if (datos == null || datos.isEmpty()) {
                Paragraph vacio = new Paragraph("No se encontraron datos para el reporte.");
                document.add(vacio);
                document.close();
                return;
            }

            // Encabezados dinÃƒÂ¡micos desde el primer map
            Map<String, Object> primeraFila = datos.get(0);
            int columnas = primeraFila.size();
            PdfPTable table = new PdfPTable(columnas);
            table.setWidthPercentage(100);
            table.setSpacingBefore(10f);
            table.setSpacingAfter(10f);

            // Puedes definir anchos relativos (igual para todas)
            float[] widths = new float[columnas];
            for (int i = 0; i < columnas; i++) {
                widths[i] = 1f;
            }
            table.setWidths(widths);

            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);

            for (String columna : primeraFila.keySet()) {
                PdfPCell cell = new PdfPCell(new Phrase(columna.toUpperCase(), headerFont));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
                cell.setPadding(6);
                cell.setBorderWidth(1);
                table.addCell(cell);
            }

            Font contentFont = FontFactory.getFont(FontFactory.HELVETICA, 10);
            for (Map<String, Object> fila : datos) {
                for (Object valor : fila.values()) {
                    PdfPCell cell = new PdfPCell(new Phrase(valor != null ? valor.toString() : "", contentFont));
                    cell.setPadding(5);
                    cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    table.addCell(cell);
                }
            }

            document.add(table);

        } catch (DocumentException e) {
            e.printStackTrace();
        } finally {
            document.close();
        }
    }
}
