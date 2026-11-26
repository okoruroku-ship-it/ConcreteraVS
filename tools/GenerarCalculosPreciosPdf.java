import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDate;

public class GenerarCalculosPreciosPdf {
    private static Font H1;
    private static Font H2;
    private static Font BODY;
    private static Font BOLD;

    public static void main(String[] args) throws Exception {
        String out = "docs/calculo_precios_actualizado.pdf";
        if (args != null && args.length > 0 && args[0] != null && !args[0].trim().isEmpty()) {
            out = args[0].trim();
        }

        File outFile = new File(out);
        if (outFile.getParentFile() != null && !outFile.getParentFile().exists()) {
            outFile.getParentFile().mkdirs();
        }

        BaseFont bf = BaseFont.createFont("C:/Windows/Fonts/arial.ttf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
        H1 = new Font(bf, 18, Font.BOLD, new BaseColor(19, 60, 103));
        H2 = new Font(bf, 13, Font.BOLD, BaseColor.BLACK);
        BODY = new Font(bf, 10, Font.NORMAL, BaseColor.BLACK);
        BOLD = new Font(bf, 10, Font.BOLD, BaseColor.BLACK);

        Document doc = new Document(PageSize.A4, 42, 42, 36, 36);
        PdfWriter.getInstance(doc, new FileOutputStream(outFile));
        doc.open();

        title(doc, "CALCULO ACTUAL DE PRECIOS - SISTEMA CONCRETERA");
        p(doc, "Fecha: " + LocalDate.now());
        p(doc, "Este documento describe la logica actualmente activa en el sistema para precio GASTO y precio VENTA.");

        section(doc, "1) Precio GASTO (actual)");
        p(doc, "Definicion: costo de materia prima por formula y por m3 (sin utilidad, sin IVA, sin zona).", BOLD);
        bullets(doc, new String[]{
                "Se suman subtotales de materiales de la formula: ARENA, GRAVA, CEMENTO, AGUA, ADITIVOS, D46, B19, GRAVA 3/4, GRAVA 3/8.",
                "Cada subtotal = cantidad_normalizada * precio_unitario de inventario_agregados.",
                "costoM3 = costoMateriaPrimaM3.",
                "totalVenta = costoM3 * volumenM3."
        });

        section(doc, "2) Precio VENTA (actual)");
        p(doc, "Definicion: costo tecnico + operacion + flete por km excedente por olla, despues utilidad e IVA.", BOLD);
        bullets(doc, new String[]{
                "kmIncluidos default = 30.",
                "costoKmExcedente default = 60.",
                "capacidadCamionM3 default = 2.",
                "viajes(ollas) = valor capturado; si no se captura, ceil(volumenM3 / capacidadCamionM3).",
                "kmExcedente = max(distanciaKm - kmIncluidos, 0).",
                "costoFlete = kmExcedente * costoKmExcedente * viajes.",
                "costoOperacionM3 default = 142.25.",
                "utilidad default = 0.20 (minimo 20%).",
                "iva default = 0.16.",
                "factorZona = 1 (la zona no altera precio)."
        });

        section(doc, "3) Formulas exactas");
        formula(doc, "costoMateriaPrima = SUM(subtotal_material_i)");
        formula(doc, "costoConcreto = costoMateriaPrima + costoOperacionM3 + costoFlete");
        formula(doc, "precioVentaNormal = costoConcreto * (1 + utilidad)");
        formula(doc, "precioVentaConIva = precioVentaNormal * (1 + iva)");
        formula(doc, "totalVenta = precioVentaConIva * volumenM3");

        section(doc, "4) Ejemplo rapido solicitado por operacion");
        p(doc, "Si distancia a obra = 330 km y km incluidos = 30:");
        bullets(doc, new String[]{
                "kmExcedente = 330 - 30 = 300",
                "cargo por olla = 300 * 60 = 18,000",
                "si son 3 ollas: flete = 18,000 * 3 = 54,000"
        });

        section(doc, "5) Campos visibles en formularios");
        bullets(doc, new String[]{
                "Distancia km: default 30, minimo 30.",
                "Cuantas ollas van a salir: obligatorio.",
                "Precio venta normal (sin IVA): visible.",
                "Precio venta con IVA: visible.",
                "Zona: removida del formulario comercial."
        });

        section(doc, "6) Referencia tecnica");
        bullets(doc, new String[]{
                "AuthController.calcularPrecioFormulaGasto(...)",
                "AuthController.calcularPrecioFormulaVenta(...)",
                "Endpoint /api/venta/formulas/{id}/precio",
                "Endpoint /api/formulas/precios/venta/lista"
        });

        doc.close();
        System.out.println("PDF generado: " + outFile.getAbsolutePath());
    }

    private static void title(Document doc, String txt) throws Exception {
        Paragraph p = new Paragraph(txt, H1);
        p.setSpacingAfter(10f);
        doc.add(p);
    }

    private static void section(Document doc, String txt) throws Exception {
        Paragraph p = new Paragraph(txt, H2);
        p.setSpacingBefore(10f);
        p.setSpacingAfter(5f);
        doc.add(p);
    }

    private static void p(Document doc, String txt) throws Exception { p(doc, txt, BODY); }

    private static void p(Document doc, String txt, Font f) throws Exception {
        Paragraph p = new Paragraph(txt, f);
        p.setSpacingAfter(4f);
        doc.add(p);
    }

    private static void formula(Document doc, String txt) throws Exception {
        Paragraph p = new Paragraph("  " + txt, BOLD);
        p.setSpacingAfter(3f);
        doc.add(p);
    }

    private static void bullets(Document doc, String[] items) throws Exception {
        com.itextpdf.text.List list = new com.itextpdf.text.List(com.itextpdf.text.List.UNORDERED);
        list.setIndentationLeft(14f);
        for (String it : items) {
            ListItem li = new ListItem(it, BODY);
            list.add(li);
        }
        doc.add(list);
    }
}

