package Utilidades;

import Modelos.Pedido;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.util.List;

public class PedidoExporterExcel {

    public void exportar(List<Pedido> pedidos, OutputStream out) {
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(out, "UTF-8"))) {
            // CSV compatible con Excel sin dependencias externas.
            writer.println("ID,Cliente,Obra,Producto,Cantidad,Fecha");
            for (Pedido p : pedidos) {
                String cliente = csv(p.getCliente());
                String obra = csv(p.getObra());
                String producto = csv(p.getProducto());
                String fecha = p.getFecha() != null ? p.getFecha().toString() : "";
                writer.println(p.getId() + "," + cliente + "," + obra + "," + producto + "," + p.getCantidad() + "," + fecha);
            }
            writer.flush();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String csv(String value) {
        if (value == null) return "\"\"";
        String escaped = value.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }
}
