package Utilidades;

import Sql.RemisionDAO;
import Modelos.Remision;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import java.io.IOException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/remisiones/pdf")
public class PDFRemision extends HttpServlet {

    private RemisionDAO remisionDAO;

    @Override
    public void init() throws ServletException {
        remisionDAO = new RemisionDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            int idRemision = Integer.parseInt(request.getParameter("id"));
            Remision remision = remisionDAO.obtenerPorId(idRemision);

            if (remision == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "RemisiÃƒÂ³n no encontrada");
                return;
            }

            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "inline; filename=remision_" + idRemision + ".pdf");

            // ConfiguraciÃƒÂ³n del documento - MÃƒÂRGENES REDUCIDOS
            Document documento = new Document(PageSize.LETTER, 40, 40, 20, 20); // Reducidos de 80,50 a 20,20
            PdfWriter writer = PdfWriter.getInstance(documento, response.getOutputStream());
            documento.open();

            // ---- ESTILOS MEJORADOS ----
            Font fontTitulo = new Font(Font.FontFamily.HELVETICA, 26, Font.BOLD, new BaseColor(41, 128, 185)); // Azul profesional
            Font fontSubtitulo = new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD, new BaseColor(52, 73, 94)); // Gris oscuro
            Font fontCeldaTitulo = new Font(Font.FontFamily.HELVETICA, 11, Font.BOLD, BaseColor.WHITE);
            Font fontCeldaContenido = new Font(Font.FontFamily.HELVETICA, 11, Font.NORMAL, new BaseColor(44, 62, 80));
            Font fontObservacionesTitulo = new Font(Font.FontFamily.HELVETICA, 13, Font.BOLD, new BaseColor(41, 128, 185));
            Font fontObservacionesTexto = new Font(Font.FontFamily.HELVETICA, 11, Font.NORMAL, new BaseColor(44, 62, 80));
            Font fontPagina = new Font(Font.FontFamily.HELVETICA, 9, Font.NORMAL, new BaseColor(149, 165, 166));

            // ---- LOGO SASVK CON LETRAS DE COLORES ----
            try {
                // Crear tabla para el logo SASVK
                PdfPTable logoTable = new PdfPTable(5);
                logoTable.setWidthPercentage(25);
                logoTable.setHorizontalAlignment(Element.ALIGN_LEFT);
                
                // Colores para cada letra segÃƒÂºn la imagen
                BaseColor colorS1 = new BaseColor(241, 140, 46); // Naranja
                BaseColor colorA = new BaseColor(41, 128, 185);  // Azul
                BaseColor colorS2 = new BaseColor(142, 68, 173); // Morado
                BaseColor colorV = new BaseColor(44, 62, 80);    // Negro/gris oscuro
                BaseColor colorK = new BaseColor(155, 175, 83);  // Verde oliva

                // Crear cada letra del logo
                PdfPCell celdaS1 = new PdfPCell(new Phrase("S", new Font(Font.FontFamily.HELVETICA, 32, Font.BOLD, colorS1)));
                PdfPCell celdaA = new PdfPCell(new Phrase("A", new Font(Font.FontFamily.HELVETICA, 32, Font.BOLD, colorA)));
                PdfPCell celdaS2 = new PdfPCell(new Phrase("S", new Font(Font.FontFamily.HELVETICA, 32, Font.BOLD, colorS2)));
                PdfPCell celdaV = new PdfPCell(new Phrase("V", new Font(Font.FontFamily.HELVETICA, 32, Font.BOLD, colorV)));
                PdfPCell celdaK = new PdfPCell(new Phrase("K", new Font(Font.FontFamily.HELVETICA, 32, Font.BOLD, colorK)));
                
                // Configurar celdas sin bordes y centradas
                PdfPCell[] celdas = {celdaS1, celdaA, celdaS2, celdaV, celdaK};
                for (PdfPCell celda : celdas) {
                    celda.setBorder(Rectangle.NO_BORDER);
                    celda.setHorizontalAlignment(Element.ALIGN_CENTER);
                    celda.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    celda.setPadding(2);
                    logoTable.addCell(celda);
                }
                
                documento.add(logoTable);
                System.out.println("*** LOGO SASVK CREADO CON LETRAS DE COLORES ***");
                
            } catch (Exception e) {
                System.err.println("Error al crear logo SASVK: " + e.getMessage());
            }

            // ESPACIADO REDUCIDO despuÃƒÂ©s del logo
            documento.add(new Paragraph(" ", new Font(Font.FontFamily.HELVETICA, 6))); // Reducido

            // ---- LÃƒÂNEA DECORATIVA ----
            try {
                PdfPTable lineaDecorativa = new PdfPTable(1);
                lineaDecorativa.setWidthPercentage(100);
                PdfPCell celdaLinea = new PdfPCell();
                celdaLinea.setFixedHeight(3);
                celdaLinea.setBackgroundColor(new BaseColor(41, 128, 185));
                celdaLinea.setBorder(Rectangle.NO_BORDER);
                lineaDecorativa.addCell(celdaLinea);
                documento.add(lineaDecorativa);
            } catch (Exception e) {
                System.err.println("Error al crear lÃƒÂ­nea decorativa: " + e.getMessage());
            }

            // ESPACIADO REDUCIDO
            documento.add(new Paragraph(" ", new Font(Font.FontFamily.HELVETICA, 6))); // Reducido

            // ---- TÃƒÂTULO CENTRADO CON MEJOR ESTILO ----
            Paragraph titulo = new Paragraph("REMISIÃƒâ€œN", fontTitulo);
            titulo.setAlignment(Element.ALIGN_CENTER);
            titulo.setSpacingAfter(15); // Reducido de 25 a 15
            documento.add(titulo);

            // ---- FECHA Y FOLIO EN LA ESQUINA SUPERIOR DERECHA ----
            try {
                PdfPTable infoSuperior = new PdfPTable(2);
                infoSuperior.setWidthPercentage(100);
                infoSuperior.setWidths(new float[]{3f, 1f});
                
                // Celda vacÃƒÂ­a para empujar contenido a la derecha
                PdfPCell celdaVacia = new PdfPCell(new Phrase(""));
                celdaVacia.setBorder(Rectangle.NO_BORDER);
                
                // InformaciÃƒÂ³n del documento
                String fechaActual = new SimpleDateFormat("dd/MM/yyyy", new Locale("es", "ES")).format(new Date());
                Paragraph infoDoc = new Paragraph();
                infoDoc.add(new Chunk("Fecha: ", new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, new BaseColor(52, 73, 94))));
                infoDoc.add(new Chunk(fechaActual, new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL, new BaseColor(52, 73, 94))));
                infoDoc.add(Chunk.NEWLINE);
                infoDoc.add(new Chunk("Folio: ", new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, new BaseColor(52, 73, 94))));
                infoDoc.add(new Chunk(remision.getFolio(), new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL, new BaseColor(52, 73, 94))));
                
                PdfPCell celdaInfo = new PdfPCell(infoDoc);
                celdaInfo.setBorder(Rectangle.NO_BORDER);
                celdaInfo.setHorizontalAlignment(Element.ALIGN_RIGHT);
                
                infoSuperior.addCell(celdaVacia);
                infoSuperior.addCell(celdaInfo);
                infoSuperior.setSpacingAfter(15); // Reducido de 20 a 15
                
                documento.add(infoSuperior);
            } catch (Exception e) {
                System.err.println("Error al crear info superior: " + e.getMessage());
            }

            // ---- TABLA PRINCIPAL CON ESTILO AZULITA ----
            PdfPTable tabla = new PdfPTable(2);
            tabla.setWidthPercentage(95);
            tabla.setHorizontalAlignment(Element.ALIGN_CENTER);
            tabla.setSpacingAfter(20); // Reducido de 25 a 20

            float[] columnWidths = {1.3f, 2.7f};
            tabla.setWidths(columnWidths);

            // Colores para la tabla (azulita profesional)
            BaseColor colorHeaderAzul = new BaseColor(52, 152, 219); // Azul claro profesional
            BaseColor colorHeaderAzulOscuro = new BaseColor(41, 128, 185); // Azul mÃƒÂ¡s oscuro
            BaseColor colorContenido = new BaseColor(250, 250, 250); // Gris muy claro

            // Agregar todas las filas con alternancia de colores
            boolean esFilaPar = true;
            agregarFilaTablaMejorada(tabla, "Folio De RemisiÃƒÂ³n", remision.getFolio(), 
                                    fontCeldaTitulo, fontCeldaContenido, colorHeaderAzul, colorContenido, esFilaPar);
            esFilaPar = !esFilaPar;

            agregarFilaTablaMejorada(tabla, "Producto", getProductoDescripcion(remision), 
                                    fontCeldaTitulo, fontCeldaContenido, colorHeaderAzulOscuro, colorContenido, esFilaPar);
            esFilaPar = !esFilaPar;

            agregarFilaTablaMejorada(tabla, "Cantidad", getCantidad(remision), 
                                    fontCeldaTitulo, fontCeldaContenido, colorHeaderAzul, colorContenido, esFilaPar);
            esFilaPar = !esFilaPar;

            agregarFilaTablaMejorada(tabla, "Fecha Entregado", formatDateSimple(remision.getFechaEntrega()), 
                                    fontCeldaTitulo, fontCeldaContenido, colorHeaderAzulOscuro, colorContenido, esFilaPar);
            esFilaPar = !esFilaPar;

            agregarFilaTablaMejorada(tabla, "Transportista", remision.getTransportista(), 
                                    fontCeldaTitulo, fontCeldaContenido, colorHeaderAzul, colorContenido, esFilaPar);
            esFilaPar = !esFilaPar;

            agregarFilaTablaMejorada(tabla, "Frente", remision.getFrente(), 
                                    fontCeldaTitulo, fontCeldaContenido, colorHeaderAzulOscuro, colorContenido, esFilaPar);
            esFilaPar = !esFilaPar;

            agregarFilaTablaMejorada(tabla, "Num Contrato", remision.getNumContrato(), 
                                    fontCeldaTitulo, fontCeldaContenido, colorHeaderAzul, colorContenido, esFilaPar);
            esFilaPar = !esFilaPar;

            agregarFilaTablaMejorada(tabla, "Destino", remision.getDestino(), 
                                    fontCeldaTitulo, fontCeldaContenido, colorHeaderAzulOscuro, colorContenido, esFilaPar);
            esFilaPar = !esFilaPar;

            agregarFilaTablaMejorada(tabla, "Tipo de ContrataciÃƒÂ³n", remision.getTipoContratacion(), 
                                    fontCeldaTitulo, fontCeldaContenido, colorHeaderAzul, colorContenido, esFilaPar);
            esFilaPar = !esFilaPar;

            agregarFilaTablaMejorada(tabla, "Fecha Entregado", formatDateLong(remision.getFechaEntrega()), 
                                    fontCeldaTitulo, fontCeldaContenido, colorHeaderAzulOscuro, colorContenido, esFilaPar);

            documento.add(tabla);

            // ---- OBSERVACIONES CON MEJOR DISEÃƒâ€˜O ----
            if (remision.getObservaciones() != null && !remision.getObservaciones().isEmpty()) {
                // Marco para observaciones
                PdfPTable marcoObservaciones = new PdfPTable(1);
                marcoObservaciones.setWidthPercentage(95);
                marcoObservaciones.setHorizontalAlignment(Element.ALIGN_CENTER);
                
                // TÃƒÂ­tulo de observaciones con fondo azul
                PdfPCell celdaTituloObs = new PdfPCell(new Phrase("OBSERVACIONES", 
                    new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, BaseColor.WHITE)));
                celdaTituloObs.setBackgroundColor(new BaseColor(41, 128, 185));
                celdaTituloObs.setPadding(10);
                celdaTituloObs.setHorizontalAlignment(Element.ALIGN_CENTER);
                celdaTituloObs.setBorderWidth(0.5f);
                celdaTituloObs.setBorderColor(new BaseColor(189, 195, 199));
                
                // Contenido de observaciones
                PdfPCell celdaContenidoObs = new PdfPCell(new Phrase(remision.getObservaciones(), fontObservacionesTexto));
                celdaContenidoObs.setBackgroundColor(new BaseColor(250, 250, 250));
                celdaContenidoObs.setPadding(15);
                celdaContenidoObs.setBorderWidth(0.5f);
                celdaContenidoObs.setBorderColor(new BaseColor(189, 195, 199));
                celdaContenidoObs.setMinimumHeight(60);
                celdaContenidoObs.setVerticalAlignment(Element.ALIGN_TOP);
                
                marcoObservaciones.addCell(celdaTituloObs);
                marcoObservaciones.addCell(celdaContenidoObs);
                marcoObservaciones.setSpacingBefore(15); // Reducido de 20 a 15
                
                documento.add(marcoObservaciones);
            }

            // ---- PIE DE PÃƒÂGINA PROFESIONAL PEGADO AL FONDO ----
            try {
                // Calcular espacio disponible hasta el final de la pÃƒÂ¡gina
                float posicionActual = writer.getVerticalPosition(true);
                float margenInferior = documento.bottomMargin();
                float espacioDisponible = posicionActual - margenInferior - 50; // 50 para el pie de pÃƒÂ¡gina
                
                // Si hay espacio, agregar espaciado para empujar el pie al fondo
                if (espacioDisponible > 0) {
                    Paragraph espaciador = new Paragraph(" ");
                    espaciador.setSpacingBefore(espacioDisponible);
                    documento.add(espaciador);
                }
                
                // LÃƒÂ­nea decorativa inferior
                PdfPTable lineaInferior = new PdfPTable(1);
                lineaInferior.setWidthPercentage(100);
                PdfPCell celdaLineaInf = new PdfPCell();
                celdaLineaInf.setFixedHeight(2);
                celdaLineaInf.setBackgroundColor(new BaseColor(41, 128, 185));
                celdaLineaInf.setBorder(Rectangle.NO_BORDER);
                lineaInferior.addCell(celdaLineaInf);
                lineaInferior.setSpacingBefore(10); // Reducido de 30 a 10
                
                documento.add(lineaInferior);
                
                // InformaciÃƒÂ³n del pie de pÃƒÂ¡gina
                ColumnText.showTextAligned(writer.getDirectContent(),
                        Element.ALIGN_CENTER,
                        new Phrase("PÃƒÂ¡gina 1 de 1 | Generado el " + 
                            new SimpleDateFormat("dd/MM/yyyy HH:mm", new Locale("es", "ES")).format(new Date()), 
                            fontPagina),
                        documento.getPageSize().getWidth() / 2,
                        30, // MÃƒÂ¡s cerca del borde inferior
                        0);
                        
            } catch (Exception e) {
                System.err.println("Error al crear pie de pÃƒÂ¡gina: " + e.getMessage());
            }

            documento.close();

        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error al generar PDF");
        }
    }

    // MÃƒÂ©todo mejorado para agregar filas con alternancia de colores
    private void agregarFilaTablaMejorada(PdfPTable tabla, String titulo, String valor, 
                                        Font fontTitulo, Font fontContenido, 
                                        BaseColor colorHeader, BaseColor colorContenido, boolean esFilaPar) {
        
        // Celda del tÃƒÂ­tulo con gradiente azul
        PdfPCell celdaTitulo = new PdfPCell(new Phrase(titulo, fontTitulo));
        celdaTitulo.setBackgroundColor(colorHeader);
        celdaTitulo.setPadding(12);
        celdaTitulo.setBorderWidth(0.5f);
        celdaTitulo.setBorderColor(new BaseColor(189, 195, 199));
        celdaTitulo.setVerticalAlignment(Element.ALIGN_MIDDLE);
        celdaTitulo.setHorizontalAlignment(Element.ALIGN_LEFT);

        // Celda del valor con color alternado
        BaseColor bgColor = esFilaPar ? colorContenido : BaseColor.WHITE;
        PdfPCell celdaValor = new PdfPCell(new Phrase(valor != null ? valor : "-", fontContenido));
        celdaValor.setBackgroundColor(bgColor);
        celdaValor.setPadding(12);
        celdaValor.setBorderWidth(0.5f);
        celdaValor.setBorderColor(new BaseColor(189, 195, 199));
        celdaValor.setVerticalAlignment(Element.ALIGN_MIDDLE);
        celdaValor.setHorizontalAlignment(Element.ALIGN_LEFT);

        tabla.addCell(celdaTitulo);
        tabla.addCell(celdaValor);
    }

    // MÃƒÂ©todo original mantenido para compatibilidad (no se usa en el nuevo diseÃƒÂ±o)
    private void agregarFilaTabla(PdfPTable tabla, String titulo, String valor, Font fontTitulo, Font fontContenido) {
        // Celda del tÃƒÂ­tulo con fondo gris claro
        PdfPCell celdaTitulo = new PdfPCell(new Phrase(titulo, fontTitulo));
        celdaTitulo.setBackgroundColor(new BaseColor(245, 245, 245));
        celdaTitulo.setPadding(8);
        celdaTitulo.setBorderWidth(1f);
        celdaTitulo.setBorderColor(BaseColor.BLACK);
        celdaTitulo.setVerticalAlignment(Element.ALIGN_MIDDLE);

        // Celda del valor con fondo blanco
        PdfPCell celdaValor = new PdfPCell(new Phrase(valor != null ? valor : "", fontContenido));
        celdaValor.setBackgroundColor(BaseColor.WHITE);
        celdaValor.setPadding(8);
        celdaValor.setBorderWidth(1f);
        celdaValor.setBorderColor(BaseColor.BLACK);
        celdaValor.setVerticalAlignment(Element.ALIGN_MIDDLE);

        tabla.addCell(celdaTitulo);
        tabla.addCell(celdaValor);
    }

    private String formatDateSimple(Timestamp fecha) {
        if (fecha == null) {
            return "";
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", new Locale("es", "ES"));
        return sdf.format(new Date(fecha.getTime()));
    }

    private String formatDateLong(Timestamp fecha) {
        if (fecha == null) {
            return "";
        }
        SimpleDateFormat sdf = new SimpleDateFormat("dd 'de' MMMM 'de' yyyy", new Locale("es", "ES"));
        return sdf.format(new Date(fecha.getTime()));
    }

    // MÃƒÂ©todos auxiliares actualizados para obtener datos reales de la base de datos
    private String getProductoDescripcion(Remision remision) {
        System.out.println("=== DEBUG PDF PRODUCTO ===");
        System.out.println("Remision es null: " + (remision == null));
        if (remision != null) {
            System.out.println("Producto en remision: '" + remision.getProducto() + "'");
        }
        System.out.println("=========================");

        // Ahora obtiene el producto directamente del objeto remision
        return (remision != null && remision.getProducto() != null && !remision.getProducto().trim().isEmpty())
                ? remision.getProducto() : "Sin producto";
    }

    private String getCantidad(Remision remision) {
        System.out.println("=== DEBUG PDF CANTIDAD ===");
        System.out.println("Remision es null: " + (remision == null));
        if (remision != null) {
            System.out.println("Cantidad en remision: " + remision.getCantidad());
        }
        System.out.println("==========================");

        // Ahora obtiene la cantidad directamente del objeto remision
        if (remision != null && remision.getCantidad() > 0) {
            // Formatear la cantidad - si es un nÃƒÂºmero entero, no mostrar decimales
            if (remision.getCantidad() == (int) remision.getCantidad()) {
                return String.valueOf((int) remision.getCantidad());
            } else {
                return String.format("%.2f", remision.getCantidad());
            }
        }
        return "0";
    }
}
