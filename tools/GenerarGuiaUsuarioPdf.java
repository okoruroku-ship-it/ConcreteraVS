import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Image;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import java.io.File;
import java.io.FileOutputStream;
import java.util.Arrays;
import java.util.Locale;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class GenerarGuiaUsuarioPdf {

    private static Font fTitle;
    private static Font fSubTitle;
    private static Font fH1;
    private static Font fH2;
    private static Font fBody;
    private static Font fBodyBold;
    private static Font fSmall;
    private static Font fWhiteBold;

    public static void main(String[] args) throws Exception {
        String outPath = "docs/guia_usuario_sistema_completa.pdf";
        if (args != null && args.length > 0 && args[0] != null && !args[0].trim().isEmpty()) {
            outPath = args[0].trim();
        }

        File outFile = new File(outPath);
        File parent = outFile.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        BaseFont bf = BaseFont.createFont("C:/Windows/Fonts/arial.ttf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
        fTitle = new Font(bf, 24, Font.BOLD, new BaseColor(15, 76, 129));
        fSubTitle = new Font(bf, 13, Font.NORMAL, new BaseColor(70, 70, 70));
        fH1 = new Font(bf, 16, Font.BOLD, new BaseColor(20, 20, 20));
        fH2 = new Font(bf, 13, Font.BOLD, new BaseColor(20, 20, 20));
        fBody = new Font(bf, 10, Font.NORMAL, BaseColor.BLACK);
        fBodyBold = new Font(bf, 10, Font.BOLD, BaseColor.BLACK);
        fSmall = new Font(bf, 9, Font.NORMAL, new BaseColor(80, 80, 80));
        fWhiteBold = new Font(bf, 10, Font.BOLD, BaseColor.WHITE);

        Document doc = new Document(PageSize.A4, 42, 42, 36, 36);
        PdfWriter.getInstance(doc, new FileOutputStream(outFile));
        doc.open();

        portada(doc);
        indice(doc);
        novedadesRecientes(doc);
        marcoGeneral(doc);
        flujoPuntaAPunta(doc);
        sesionesYModulos(doc);
        tablasRelaciones(doc);
        reglasNegocioCriticas(doc);
        controlesOperacion(doc);
        anexoCapturas(doc);

        doc.close();
        System.out.println("PDF generado en: " + outFile.getAbsolutePath());
    }

    private static void portada(Document doc) throws Exception {
        addLogo(doc);
        addSpace(doc, 10);
        addCentered(doc, "GUIA COMPLETA DE USO DEL SISTEMA", fTitle);
        addCentered(doc, "SASVK ERP Concretera", fSubTitle);
        addCentered(doc, "Enfoque usuario final por sesion y modulo", fSubTitle);
        addCentered(doc, "Autor: Jonathan de leon luna", fSmall);
        addSpace(doc, 8);
        addCentered(doc, "Version: " + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")), fSmall);
        addCentered(doc, "Base operativa: localhost:8080/ConcreteraUX", fSmall);
        addSpace(doc, 16);

        paragraph(doc,
                "Objetivo de esta guia: que cualquier usuario operativo pueda usar el sistema de forma correcta, "
                        + "entender que datos capturar, que resultado esperar y como se conecta cada area con las demas.",
                fBody);
        addSpace(doc, 10);
        paragraph(doc,
                "Esta guia esta orientada a trabajo real diario: ventas, laboratorio, gerencia, compras, "
                        + "contaduria y administracion. Incluye flujo de negocio, modulos, tablas de datos y controles.",
                fBody);
        addSpace(doc, 8);
        paragraph(doc, "Objetivo de desarrollo del ERP:", fBodyBold);
        paragraph(doc,
                "Centralizar la operacion completa de una planta concretera en un sistema relacional, "
                        + "asegurando trazabilidad de punta a punta (venta -> laboratorio -> produccion -> inventario -> remision -> facturacion), "
                        + "con control por planta, auditoria y soporte para decisiones operativas en tiempo real.",
                fBody);

        doc.newPage();
    }

    private static void indice(Document doc) throws Exception {
        h1(doc, "Indice rapido");
        bullet(doc, "1. Novedades recientes implementadas");
        bullet(doc, "2. Marco general del sistema");
        bullet(doc, "3. Flujo completo de punta a punta");
        bullet(doc, "4. Sesiones y modulos por rol");
        bullet(doc, "5. Relacion de tablas y datos (explicado para usuario)");
        bullet(doc, "6. Reglas de negocio criticas que debes respetar");
        bullet(doc, "7. Controles operativos y checklist diario");
        bullet(doc, "8. Anexo visual de capturas sugeridas por modulo");
        addSpace(doc, 8);
        paragraph(doc,
                "Nota: el sistema es multi-rol. Cada sesion ve modulos distintos segun permisos y planta asignada.",
                fSmall);
        doc.newPage();
    }

    private static void novedadesRecientes(Document doc) throws Exception {
        h1(doc, "1) Novedades recientes implementadas");
        bullet(doc, "Cotizacion reactivada como simulacion de venta con formulario tipo wizard (SweetAlert steps).");
        bullet(doc, "Ventas y cotizaciones usan captura homologada: cliente, formula, m3, ubicacion y fechas de suministro.");
        bullet(doc, "Calculo de precio por formula/m3 integrado en flujo comercial.");
        bullet(doc, "Formulas aisladas por planta: cada planta ve solo sus formulas.");
        bullet(doc, "Formula ampliada con agregados: Diesel, D46 (ML), B19 (ML), Grava 3/4 (KG), Grava 3/8 (KG).");
        bullet(doc, "Surtido en produccion con descuento atomico de inventario por formula y remision ligada a la venta.");
        bullet(doc, "Agenda de produccion se crea automaticamente para ventas confirmadas/suministradas.");
        addSpace(doc, 6);
        paragraph(doc,
                "Importante: cotizacion no debe ejecutar surtido ni descontar inventario; solo genera estimado comercial.",
                fBodyBold);
        doc.newPage();
    }

    private static void marcoGeneral(Document doc) throws Exception {
        h1(doc, "2) Marco general del sistema");
        paragraph(doc, "El sistema trabaja por sesion de usuario y por planta. Esto significa:", fBody);
        bullet(doc, "Cada usuario inicia sesion y entra a su contenedor de trabajo.");
        bullet(doc, "El menu lateral cambia segun rol (venta, laboratorio, gerente, etc.).");
        bullet(doc, "La mayoria de listados y procesos se filtran por planta para no mezclar informacion.");
        bullet(doc, "Los procesos clave guardan trazabilidad: quien hizo que, cuando y sobre que registro.");

        addSpace(doc, 8);
        h2(doc, "1.1 Cadena operativa principal");
        bullet(doc, "Venta crea cliente, nota/cotizacion y venta.");
        bullet(doc, "Laboratorio valida calidad (slump, pruebas, formulas).");
        bullet(doc, "Gerente surte produccion con formula y descuenta agregados.");
        bullet(doc, "Gerente registra entradas de suministro (suma inventario).");
        bullet(doc, "Contaduria/admin facturan, controlan inventario y mantenimientos.");
        bullet(doc, "Comprador gestiona ordenes y recepcion de materiales.");

        addSpace(doc, 8);
        h2(doc, "1.2 Que gana el usuario si lo usa bien");
        bullet(doc, "Evita faltantes: inventario refleja salidas por formula y entradas por suministro.");
        bullet(doc, "Evita errores de calidad: no se surte sin aprobacion de laboratorio.");
        bullet(doc, "Evita retrabajo administrativo: cada modulo actualiza al siguiente.");
        bullet(doc, "Facilita auditoria: hay historial de movimientos y documentos PDF.");
        doc.newPage();
    }

    private static void flujoPuntaAPunta(Document doc) throws Exception {
        h1(doc, "3) Flujo completo de punta a punta (operacion real)");
        paragraph(doc,
                "Este es el flujo recomendado para una operacion completa. Si se respeta este orden, "
                        + "las areas se sincronizan y los datos quedan consistentes.",
                fBody);

        PdfPTable t = new PdfPTable(new float[]{1.1f, 2.4f, 2.7f, 2.7f});
        t.setWidthPercentage(100);
        t.setSpacingBefore(8f);
        t.setSpacingAfter(8f);
        head(t, "Paso");
        head(t, "Area / Sesion");
        head(t, "Que hace el usuario");
        head(t, "Que actualiza en datos");

        row(t, "1", "VENTA", "Captura cliente y formula. Cotiza o vende por m3 con calculo de precio.",
                "clientes, notas_ventas, nota_venta_detalle");
        row(t, "2", "LABORATORIO", "Aprueba slump y registra prueba de consistencia.",
                "laboratorio_aprobaciones, pruebas_calidad");
        row(t, "3", "GERENTE", "Surte produccion segun formula autorizada.",
                "inventario_agregados (descuento), movimientos_inventario_agregados, remisiones");
        row(t, "4", "GERENTE", "Registra entrada de suministros (si llego material).",
                "notas_suministro + aumento en inventario_agregados");
        row(t, "5", "CONTADURIA", "Factura y controla estado administrativo.",
                "facturacion_remision, cfdi_eventos, notas_ventas");
        row(t, "6", "CONTADURIA/MANTO", "Acepta solicitud de mantenimiento y genera ficha.",
                "mantenimientos, unidades_moviles, historial de estatus");
        doc.add(t);

        paragraph(doc,
                "Regla central: toda salida de agregados por produccion debe quedar ligada a formula y remision. "
                        + "Toda entrada debe quedar ligada a nota de suministro. Cotizacion es simulacion y no toca inventario.",
                fBodyBold);
        doc.newPage();
    }

    private static void sesionesYModulos(Document doc) throws Exception {
        h1(doc, "4) Sesiones y modulos por rol (guia de uso)");
        paragraph(doc, "Cada sesion se explica en lenguaje operativo: para que sirve, como usarla y que esperar.", fBody);

        sesionVenta(doc);
        sesionContaduria(doc);
        sesionComprador(doc);
        sesionLaboratorio(doc);
        sesionGerente(doc);
        sesionAdmin(doc);
    }

    private static void sesionVenta(Document doc) throws Exception {
        h2(doc, "3.1 Sesion VENTA");
        bullet(doc, "Objetivo: convertir prospecto en cotizacion o venta, con precio por formula y m3.");
        bullet(doc, "Modulos principales: Clientes, Cotizaciones, Ventas, Pagos, Facturacion.");
        bullet(doc, "Uso sugerido diario:");
        bullet(doc, "  - 1) Verifica datos fiscales y de obra del cliente.");
        bullet(doc, "  - 2) En wizard captura formula, m3, ubicacion, fecha de suministro y clausulas.");
        bullet(doc, "  - 3) Sistema calcula precio estimado por formula/m3 antes de guardar.");
        bullet(doc, "  - 4) Si es cotizacion, queda en simulacion; si es venta confirmada, entra al flujo operativo.");
        bullet(doc, "  - 5) Registra pagos y saldo.");
        bullet(doc, "  - 6) Pasa a facturacion cuando corresponda.");
        paragraph(doc, "Tablas impactadas: clientes, notas_ventas, nota_venta_detalle, pagos, agenda_pedidos.", fSmall);
        addSpace(doc, 6);
    }

    private static void sesionContaduria(Document doc) throws Exception {
        h2(doc, "3.2 Sesion CONTADURIA / ADMINISTRACION");
        bullet(doc, "Objetivo: control financiero, inventarios operativos y seguimiento documental.");
        bullet(doc, "Modulos: Notas de venta, Facturacion, Concreteras, Inventarios, Agregados, Personal, Mantenimientos, Consumo, Precios de formulas.");
        bullet(doc, "Uso sugerido diario:");
        bullet(doc, "  - 1) Validar notas listas para facturar.");
        bullet(doc, "  - 2) Emitir y registrar facturas/folios.");
        bullet(doc, "  - 3) Revisar inventario y consumo por planta.");
        bullet(doc, "  - 4) Atender solicitudes de mantenimiento.");
        bullet(doc, "  - 5) Revisar consistencia entre ventas, remisiones e inventario.");
        paragraph(doc, "Tablas impactadas: facturacion_remision, cfdi_eventos, inventario, inventario_agregados, mantenimientos, personal.", fSmall);
        addSpace(doc, 6);
    }

    private static void sesionComprador(Document doc) throws Exception {
        h2(doc, "3.3 Sesion COMPRADOR");
        bullet(doc, "Objetivo: asegurar abastecimiento sin romper operacion.");
        bullet(doc, "Modulos: Ordenes, Recepcion, Flujo Requisicion-OC, Inventario, Consumo.");
        bullet(doc, "Uso sugerido diario:");
        bullet(doc, "  - 1) Revisar stock bajo y necesidades.");
        bullet(doc, "  - 2) Levantar orden de compra y seguimiento.");
        bullet(doc, "  - 3) Registrar recepcion real del material.");
        bullet(doc, "  - 4) Confirmar reflejo en inventario.");
        paragraph(doc, "Tablas impactadas: orden_compra, ordenes_compra_ext, requisiciones_compra, consumo_inventario, inventario.", fSmall);
        addSpace(doc, 6);
    }

    private static void sesionLaboratorio(Document doc) throws Exception {
        h2(doc, "3.4 Sesion LABORATORIO");
        bullet(doc, "Objetivo: asegurar calidad antes de surtido y trazabilidad de pruebas.");
        bullet(doc, "Modulos: Aprobacion slump, Muestras/Pruebas, Formulas.");
        bullet(doc, "Uso sugerido diario:");
        bullet(doc, "  - 1) Revisar pendientes de aprobacion de slump.");
        bullet(doc, "  - 2) Registrar pruebas de consistencia.");
        bullet(doc, "  - 3) Mantener formulas activas y actualizadas por planta.");
        bullet(doc, "  - 4) Definir dosificacion de materiales, incluyendo nuevos agregados operativos.");
        bullet(doc, "  - 5) Bloquear o alertar si hay no conformidad.");
        paragraph(doc, "Tablas impactadas: laboratorio_aprobaciones, pruebas_calidad, formulas, formula_detalle_componentes, laboratorio_muestras.", fSmall);
        addSpace(doc, 6);
    }

    private static void sesionGerente(Document doc) throws Exception {
        h2(doc, "3.5 Sesion GERENTE / GERENTE_PRODUCCION");
        bullet(doc, "Objetivo: ejecutar produccion diaria con control de inventario real.");
        bullet(doc, "Modulos: Cronograma, Dosificacion, Entradas suministro, Mi concretera, Inventario.");
        bullet(doc, "Uso sugerido diario:");
        bullet(doc, "  - 1) Abrir cronograma y priorizar pedidos del dia.");
        bullet(doc, "  - 2) Validar que pedido tenga aprobacion de laboratorio.");
        bullet(doc, "  - 3) Surtir por formula (descuento atomico por planta y materiales).");
        bullet(doc, "  - 4) Registrar entradas cuando llega suministro (se suma inventario).");
        bullet(doc, "  - 5) Generar/consultar fichas PDF de surtido y suministro.");
        paragraph(doc, "Tablas impactadas: inventario_agregados, movimientos_inventario_agregados, notas_suministro, remisiones, produccion, agenda_pedidos.", fSmall);
        addSpace(doc, 6);
    }

    private static void sesionAdmin(Document doc) throws Exception {
        h2(doc, "3.6 Sesion ADMIN");
        bullet(doc, "Objetivo: administracion global de catalogos, usuarios, operacion y supervision.");
        bullet(doc, "Modulos amplios: ventas, inventario, operacion, configuracion, usuarios, reportes.");
        bullet(doc, "Uso sugerido: mantenimiento de datos maestros y monitoreo general.");
        paragraph(doc, "Tablas frecuentes: usuarios, clientes, pedidos, reportes, inventario, concreteras.", fSmall);
        doc.newPage();
    }

    private static void tablasRelaciones(Document doc) throws Exception {
        h1(doc, "5) Relacion de tablas y datos (explicado para usuario)");
        paragraph(doc,
                "No necesitas ser tecnico para usar esta seccion. Te dice donde vive cada dato clave "
                        + "y por que importa en tu trabajo diario.",
                fBody);

        PdfPTable t = new PdfPTable(new float[]{2.0f, 2.5f, 3.0f});
        t.setWidthPercentage(100);
        t.setSpacingBefore(8f);
        head(t, "Grupo de datos");
        head(t, "Tablas principales");
        head(t, "Uso para el usuario");

        row(t, "Comercial", "clientes, notas_ventas, nota_venta_detalle, pagos",
                "Registro de cotizacion/venta, detalle por formula-m3, estatus y cobranza.");
        row(t, "Programacion", "agenda_pedidos, despacho_programacion",
                "Planificacion de entregas y secuencia operativa.");
        row(t, "Calidad", "laboratorio_aprobaciones, pruebas_calidad, formulas, formula_detalle_componentes",
                "Control de slump, consistencia y receta de produccion.");
        row(t, "Produccion", "produccion, remisiones, remisiones_detalle",
                "Ejecucion de surtido y evidencia de entrega.");
        row(t, "Inventario agregados", "inventario_agregados, movimientos_inventario_agregados, notas_suministro",
                "Entradas y salidas reales de agregados.");
        row(t, "Compras", "requisiciones_compra, orden_compra, ordenes_compra_ext, cotizaciones_compra",
                "Abastecimiento y recepcion.");
        row(t, "Mantenimiento", "mantenimientos, mantenimientos_preventivos, unidades_moviles",
                "Solicitudes, aceptacion y seguimiento de unidades.");
        row(t, "Fiscal/Conta", "facturacion_remision, cfdi_eventos, polizas_contables, cuentas_por_pagar",
                "Facturacion y control administrativo.");
        row(t, "Gobierno", "usuarios, rbac_permisos_rol, rbac_permisos_usuario, auditoria_eventos_detalle",
                "Permisos, seguridad y trazabilidad.");
        doc.add(t);

        addSpace(doc, 8);
        paragraph(doc,
                "Relacion critica de inventario: formula + m3 surtidos => salida de inventario_agregados. "
                        + "Entrada de suministro => suma en inventario_agregados. "
                        + "Movimientos guardan historial para auditoria.",
                fBodyBold);
        doc.newPage();
    }

    private static void reglasNegocioCriticas(Document doc) throws Exception {
        h1(doc, "6) Reglas de negocio criticas que debes respetar");
        bullet(doc, "No surtir pedido si no tiene aprobacion de laboratorio.");
        bullet(doc, "No registrar entrada sin material, cantidad y referencia valida.");
        bullet(doc, "Toda salida por produccion debe quedar ligada a nota/remision.");
        bullet(doc, "No descontar inventario en cotizaciones, solo en surtido real.");
        bullet(doc, "Las formulas deben consultarse y operarse por planta.");
        bullet(doc, "Toda factura debe corresponder a venta/remision existente.");
        bullet(doc, "No usar modulos fuera de tu rol, evita registros en sesion incorrecta.");
        bullet(doc, "Siempre revisar planta activa para no contaminar datos.");

        addSpace(doc, 8);
        h2(doc, "5.1 Errores frecuentes y como evitarlos");
        bullet(doc, "Error: capturar cliente sin datos completos.");
        bullet(doc, "Prevencion: validar RFC, razon social, obra y direccion de entrega.");
        bullet(doc, "Error: surtir sin formula correcta.");
        bullet(doc, "Prevencion: confirmar formula vigente en laboratorio antes de surtir.");
        bullet(doc, "Error: inventario descuadrado.");
        bullet(doc, "Prevencion: registrar TODAS las entradas y TODAS las salidas en sistema.");

        addSpace(doc, 8);
        h2(doc, "5.2 Reglas de oro por rol");
        bullet(doc, "VENTA: no facturar antes de validar estatus de venta/remision.");
        bullet(doc, "LABORATORIO: no dejar pruebas pendientes al cierre de turno.");
        bullet(doc, "GERENTE: no cerrar jornada sin revisar consumos y entradas.");
        bullet(doc, "CONTADURIA: no cerrar periodo sin cruce de inventario vs documentos.");
        bullet(doc, "COMPRADOR: no liberar recepcion sin verificacion fisica.");
        doc.newPage();
    }

    private static void controlesOperacion(Document doc) throws Exception {
        h1(doc, "7) Controles operativos y checklist diario");
        paragraph(doc,
                "Usa esta lista al inicio y cierre de cada turno. Reduce errores y mantiene continuidad entre areas.",
                fBody);

        PdfPTable t = new PdfPTable(new float[]{2.2f, 3.8f, 2.2f});
        t.setWidthPercentage(100);
        t.setSpacingBefore(8f);
        head(t, "Momento");
        head(t, "Control");
        head(t, "Responsable");

        row(t, "Inicio turno", "Revisar pendientes de venta, cronograma y stock de agregados.", "Venta + Gerente");
        row(t, "Previo surtido", "Validar aprobacion de slump y formula vigente.", "Laboratorio + Gerente");
        row(t, "Durante operacion", "Registrar en tiempo real salidas y entradas.", "Gerente + Comprador");
        row(t, "Previo facturar", "Conciliar venta, remision, monto y cliente.", "Contaduria");
        row(t, "Cierre turno", "Revisar movimientos de inventario y pendientes de mantenimiento.", "Gerente + Contaduria");
        row(t, "Cierre dia", "Exportar evidencias PDF clave y respaldar seguimiento.", "Administracion");
        doc.add(t);

        addSpace(doc, 8);
        h2(doc, "6.1 Entregables diarios recomendados");
        bullet(doc, "Listado de ventas del dia con estatus.");
        bullet(doc, "Bitacora de aprobaciones y pruebas de laboratorio.");
        bullet(doc, "Movimientos de inventario agregados (entradas/salidas).");
        bullet(doc, "Remisiones y fichas operativas generadas.");
        bullet(doc, "Mantenimientos abiertos/aceptados/cerrados.");
        doc.newPage();
    }

    private static void anexoCapturas(Document doc) throws Exception {
        h1(doc, "8) Anexo visual (capturas reales por modulo)");
        File dir = new File("docs/capturas_modulos");
        File[] captures = dir.exists() ? dir.listFiles((d, n) -> n.toLowerCase(Locale.ROOT).endsWith(".png")) : new File[0];
        if (captures == null) captures = new File[0];
        Arrays.sort(captures, (a, b) -> a.getName().compareToIgnoreCase(b.getName()));

        paragraph(doc,
                "Se integran capturas reales obtenidas automaticamente desde el sistema en ejecucion por rol y modulo.",
                fSmall);
        paragraph(doc, "Total de capturas detectadas: " + captures.length, fSmall);
        addSpace(doc, 8);
        if (captures.length == 0) {
            paragraph(doc, "No se encontraron archivos en docs/capturas_modulos.", fBodyBold);
            return;
        }

        for (File cap : captures) {
            String label = formatCaptureName(cap.getName());
            h2(doc, label);
            try {
                Image img = Image.getInstance(cap.getAbsolutePath());
                float maxW = PageSize.A4.getWidth() - 84;
                float maxH = PageSize.A4.getHeight() - 170;
                img.scaleToFit(maxW, maxH);
                img.setAlignment(Element.ALIGN_CENTER);
                doc.add(img);
            } catch (Exception ex) {
                paragraph(doc, "No se pudo cargar: " + cap.getName(), fSmall);
            }
            doc.newPage();
        }
    }

    private static String formatCaptureName(String fileName) {
        String base = fileName;
        if (base.toLowerCase(Locale.ROOT).endsWith(".png")) {
            base = base.substring(0, base.length() - 4);
        }
        String[] parts = base.split("__", 2);
        String rol = parts.length > 1 ? parts[0] : "modulo";
        String modulo = parts.length > 1 ? parts[1] : parts[0];
        return "Rol: " + rol.toUpperCase(Locale.ROOT) + " | Modulo: " + modulo.replace('_', ' ');
    }

    private static void addLogo(Document doc) {
        try {
            File logo = new File("web/resources/logo.png");
            if (!logo.exists()) {
                return;
            }
            Image img = Image.getInstance(logo.getAbsolutePath());
            img.scaleToFit(120, 120);
            img.setAlignment(Element.ALIGN_CENTER);
            doc.add(img);
        } catch (Exception ignored) {
        }
    }

    private static void h1(Document doc, String text) throws DocumentException {
        Paragraph p = new Paragraph(text, fH1);
        p.setSpacingBefore(6f);
        p.setSpacingAfter(6f);
        doc.add(p);
    }

    private static void h2(Document doc, String text) throws DocumentException {
        Paragraph p = new Paragraph(text, fH2);
        p.setSpacingBefore(4f);
        p.setSpacingAfter(4f);
        doc.add(p);
    }

    private static void paragraph(Document doc, String text, Font font) throws DocumentException {
        Paragraph p = new Paragraph(text, font);
        p.setSpacingBefore(2f);
        p.setSpacingAfter(3f);
        p.setLeading(15f);
        doc.add(p);
    }

    private static void bullet(Document doc, String text) throws DocumentException {
        Paragraph p = new Paragraph("- " + text, fBody);
        p.setSpacingBefore(1f);
        p.setSpacingAfter(2f);
        p.setLeading(14f);
        doc.add(p);
    }

    private static void addCentered(Document doc, String text, Font f) throws DocumentException {
        Paragraph p = new Paragraph(text, f);
        p.setAlignment(Element.ALIGN_CENTER);
        p.setSpacingAfter(4f);
        doc.add(p);
    }

    private static void addSpace(Document doc, float h) throws DocumentException {
        Paragraph p = new Paragraph(" ", fBody);
        p.setSpacingAfter(h);
        doc.add(p);
    }

    private static void head(PdfPTable t, String tx) {
        PdfPCell c = new PdfPCell(new Phrase(tx, fWhiteBold));
        c.setHorizontalAlignment(Element.ALIGN_CENTER);
        c.setVerticalAlignment(Element.ALIGN_MIDDLE);
        c.setBackgroundColor(new BaseColor(15, 76, 129));
        c.setPadding(6f);
        c.setBorderColor(new BaseColor(15, 76, 129));
        t.addCell(c);
    }

    private static void row(PdfPTable t, String a, String b, String c, String d) {
        cell(t, a);
        cell(t, b);
        cell(t, c);
        cell(t, d);
    }

    private static void row(PdfPTable t, String a, String b, String c) {
        cell(t, a);
        cell(t, b);
        cell(t, c);
    }

    private static void cell(PdfPTable t, String tx) {
        PdfPCell c = new PdfPCell(new Phrase(tx, fBody));
        c.setPadding(5f);
        c.setVerticalAlignment(Element.ALIGN_TOP);
        c.setBorderColor(new BaseColor(205, 213, 224));
        c.setUseAscender(true);
        c.setUseDescender(true);
        t.addCell(c);
    }
}

