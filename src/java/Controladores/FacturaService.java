package Controladores;

import Modelos.NotaVenta;
import Sql.Conexion;
import Sql.NotaVentaDAO;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FacturaService {

    private final NotaVentaDAO notaVentaDAO;
    private final Gson gson = new Gson();
    private final String satApiUrl = leerConfig("SAT_API_URL");
    private final String satApiToken = leerConfig("SAT_API_TOKEN");

    public FacturaService(NotaVentaDAO notaVentaDAO) {
        this.notaVentaDAO = notaVentaDAO;
    }

    public void generarFacturas(List<Integer> idsVentas, String metodoPago, String formaPago, String usoCFDI) {
        if (idsVentas == null || idsVentas.isEmpty()) {
            throw new IllegalArgumentException("Lista de ventas no puede estar vacia");
        }

        for (Integer idVenta : idsVentas) {
            NotaVenta venta = notaVentaDAO.obtenerPorId(idVenta);
            if (venta != null) {
                generarFacturaIndividual(venta, metodoPago, formaPago, usoCFDI);
            }
        }
    }

    private void generarFacturaIndividual(NotaVenta venta, String metodoPago, String formaPago, String usoCFDI) {
        try {
            Map<String, Object> resultado = solicitarTimbrado(venta, metodoPago, formaPago, usoCFDI);
            actualizarEstadoFactura(venta.getId(), resultado);
        } catch (Exception e) {
            System.err.println("Error al generar factura para venta " + venta.getId() + ": " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("No se pudo facturar la venta " + venta.getId(), e);
        }
    }

    private Map<String, Object> solicitarTimbrado(NotaVenta venta, String metodoPago, String formaPago, String usoCFDI) throws Exception {
        if (satApiUrl == null || satApiUrl.trim().isEmpty()) {
            throw new IllegalStateException("SAT_API_URL no configurada. Configura tu API SAT antes de facturar.");
        }

        Map<String, Object> payload = construirPayloadFactura(venta, metodoPago, formaPago, usoCFDI);
        String requestJson = gson.toJson(payload);

        HttpURLConnection conn = (HttpURLConnection) new URL(satApiUrl).openConnection();
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setConnectTimeout(12000);
        conn.setReadTimeout(30000);
        conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        if (satApiToken != null && !satApiToken.trim().isEmpty()) {
            conn.setRequestProperty("Authorization", "Bearer " + satApiToken.trim());
        }

        try (OutputStream os = conn.getOutputStream()) {
            os.write(requestJson.getBytes(StandardCharsets.UTF_8));
        }

        int code = conn.getResponseCode();
        InputStream stream = code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream();
        String responseBody = leerStream(stream);

        if (code < 200 || code >= 300) {
            throw new RuntimeException("API SAT respondio " + code + ": " + responseBody);
        }

        Type mapType = new TypeToken<Map<String, Object>>() {
        }.getType();
        Map<String, Object> response = gson.fromJson(responseBody, mapType);
        if (response == null) {
            throw new RuntimeException("Respuesta vacia de API SAT");
        }
        return response;
    }

    private Map<String, Object> construirPayloadFactura(NotaVenta venta, String metodoPago, String formaPago, String usoCFDI) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("ventaId", venta.getId());
        payload.put("clienteId", venta.getCliente());
        payload.put("fecha", venta.getFecha() != null ? venta.getFecha().toString() : null);
        payload.put("total", venta.getTotal());
        payload.put("plantaId", venta.getPlantaId());
        payload.put("metodoPago", metodoPago);
        payload.put("formaPago", formaPago);
        payload.put("usoCFDI", usoCFDI);
        payload.put("tipoPago", venta.getTipoPago());
        payload.put("estadoVenta", venta.getEstadoVenta());
        return payload;
    }

    private void actualizarEstadoFactura(int idVenta, Map<String, Object> satData) {
        String sql = "UPDATE notas_ventas SET estado_venta = ? WHERE id = ?";
        String nuevoEstado = "Facturada";

        try (Connection con = new Conexion().getDataSource().getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado);
            ps.setInt(2, idVenta);
            ps.executeUpdate();
        } catch (Exception ex) {
            System.err.println("No se pudo actualizar estado de facturacion en notas_ventas: " + ex.getMessage());
        }

        try {
            guardarBitacoraFacturacion(idVenta, satData);
        } catch (Exception ex) {
            System.err.println("No se pudo guardar bitacora de facturacion: " + ex.getMessage());
        }
    }

    private void guardarBitacoraFacturacion(int idVenta, Map<String, Object> satData) throws Exception {
        if (satData == null || satData.isEmpty()) {
            return;
        }

        String sql = "INSERT INTO facturacion_remision (nota_venta_id, remision_id, numero_factura, fc_validado) VALUES (?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE numero_factura = VALUES(numero_factura), fc_validado = VALUES(fc_validado)";

        Object numeroFactura = satData.get("numeroFactura");
        if (numeroFactura == null) {
            numeroFactura = satData.get("uuid");
        }
        Object fcValidado = satData.get("fcValidado");
        int remisionId = obtenerRemisionIdPorNota(idVenta);
        if (remisionId <= 0) {
            return;
        }

        try (Connection con = new Conexion().getDataSource().getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idVenta);
            ps.setInt(2, remisionId);
            ps.setString(3, numeroFactura != null ? numeroFactura.toString() : null);
            ps.setInt(4, parseBooleanLike(fcValidado) ? 1 : 0);
            ps.executeUpdate();
        }
    }

    private int obtenerRemisionIdPorNota(int notaVentaId) {
        String sql = "SELECT id FROM remisiones WHERE nota_venta_id = ? ORDER BY id DESC LIMIT 1";
        try (Connection con = new Conexion().getDataSource().getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, notaVentaId);
            try (java.sql.ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        } catch (Exception ex) {
            System.err.println("No se pudo obtener remision para nota " + notaVentaId + ": " + ex.getMessage());
        }
        return -1;
    }

    private boolean parseBooleanLike(Object value) {
        if (value == null) {
            return false;
        }
        String v = value.toString().trim().toLowerCase();
        return "1".equals(v) || "true".equals(v) || "si".equals(v) || "yes".equals(v);
    }

    private String leerStream(InputStream is) throws Exception {
        if (is == null) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
        }
        return sb.toString();
    }

    private String leerConfig(String key) {
        String v = System.getenv(key);
        if (v == null || v.trim().isEmpty()) {
            v = System.getProperty(key);
        }
        return v;
    }
}
