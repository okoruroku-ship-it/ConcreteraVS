package Utilidades;

import Modelos.Pedido;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import java.io.OutputStream;
import java.util.List;

public class PedidoExporterPDF {

    public void exportar(List<Pedido> pedidos, OutputStream out) {
        try {
            Document doc = new Document();
            PdfWriter.getInstance(doc, out);
            doc.open();

            doc.add(new Paragraph("Listado de Pedidos", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18)));
            doc.add(Chunk.NEWLINE);

            PdfPTable table = new PdfPTable(6);
            table.setWidthPercentage(100);
            table.addCell("ID");
            table.addCell("Cliente");
            table.addCell("Obra");
            table.addCell("Producto");
            table.addCell("Cantidad");
            table.addCell("Fecha");

            for (Pedido p : pedidos) {
                table.addCell(String.valueOf(p.getId()));
                table.addCell(p.getCliente());
                table.addCell(p.getObra());
                table.addCell(p.getProducto());
                table.addCell(String.valueOf(p.getCantidad()));
                table.addCell(p.getFecha().toString());
            }

            doc.add(table);
            doc.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
