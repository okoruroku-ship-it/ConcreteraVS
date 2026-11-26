import re
from pathlib import Path
from xml.sax.saxutils import escape

from reportlab.lib import colors
from reportlab.lib.enums import TA_CENTER, TA_LEFT
from reportlab.lib.pagesizes import letter
from reportlab.lib.styles import ParagraphStyle, getSampleStyleSheet
from reportlab.lib.units import inch
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.platypus import HRFlowable, PageBreak, Paragraph, Preformatted, SimpleDocTemplate, Spacer


ROOT = Path(__file__).resolve().parent
SOURCE = ROOT / "guia_calculo_precios_jonathan.md"
OUTPUT = ROOT / "GUIA_CALCULO_PRECIOS_JONATHAN_DE_LEON_LUNA.pdf"
WINDOWS_FONTS = Path(r"C:\Windows\Fonts")

PALETTE = {
    "navy": colors.HexColor("#0f3d5e"),
    "blue": colors.HexColor("#1f6aa5"),
    "gold": colors.HexColor("#c58a38"),
    "sand": colors.HexColor("#f6efe5"),
    "mint": colors.HexColor("#edf7f2"),
    "sky": colors.HexColor("#edf5ff"),
    "rose": colors.HexColor("#fff1ef"),
    "ink": colors.HexColor("#233142"),
    "slate": colors.HexColor("#586779"),
    "line": colors.HexColor("#d8e0e8"),
}


def try_register_font(name, filename):
    path = WINDOWS_FONTS / filename
    if path.exists():
        pdfmetrics.registerFont(TTFont(name, str(path)))
        return True
    return False


def register_fonts():
    fonts = {
        "body": "Helvetica",
        "body_bold": "Helvetica-Bold",
        "display": "Helvetica",
        "display_bold": "Helvetica-Bold",
        "code": "Courier",
    }

    georgia_ok = (
        try_register_font("GuideGeorgia", "georgia.ttf")
        and try_register_font("GuideGeorgiaBold", "georgiab.ttf")
        and try_register_font("GuideGeorgiaItalic", "georgiai.ttf")
        and try_register_font("GuideGeorgiaBoldItalic", "georgiaz.ttf")
    )
    if georgia_ok:
        pdfmetrics.registerFontFamily(
            "GuideGeorgiaFamily",
            normal="GuideGeorgia",
            bold="GuideGeorgiaBold",
            italic="GuideGeorgiaItalic",
            boldItalic="GuideGeorgiaBoldItalic",
        )
        fonts["body"] = "GuideGeorgia"
        fonts["body_bold"] = "GuideGeorgiaBold"

    segoe_ok = (
        try_register_font("GuideSegoe", "segoeui.ttf")
        and try_register_font("GuideSegoeBold", "segoeuib.ttf")
        and try_register_font("GuideSegoeItalic", "segoeuii.ttf")
        and try_register_font("GuideSegoeBoldItalic", "segoeuiz.ttf")
    )
    if segoe_ok:
        pdfmetrics.registerFontFamily(
            "GuideSegoeFamily",
            normal="GuideSegoe",
            bold="GuideSegoeBold",
            italic="GuideSegoeItalic",
            boldItalic="GuideSegoeBoldItalic",
        )
        fonts["display"] = "GuideSegoe"
        fonts["display_bold"] = "GuideSegoeBold"

    try_register_font("GuideConsolas", "consola.ttf")
    if "GuideConsolas" in pdfmetrics.getRegisteredFontNames():
        fonts["code"] = "GuideConsolas"

    return fonts


FONTS = register_fonts()


def build_styles():
    styles = getSampleStyleSheet()

    base = ParagraphStyle(
        "GuideBase",
        parent=styles["BodyText"],
        fontName=FONTS["body"],
        fontSize=10.7,
        leading=15.8,
        textColor=PALETTE["ink"],
        alignment=TA_LEFT,
        spaceAfter=10,
    )
    title = ParagraphStyle(
        "GuideTitle",
        parent=base,
        fontName=FONTS["display_bold"],
        fontSize=25,
        leading=31,
        alignment=TA_CENTER,
        textColor=PALETTE["navy"],
        spaceAfter=10,
    )
    subtitle = ParagraphStyle(
        "GuideSubtitle",
        parent=base,
        fontName=FONTS["display"],
        fontSize=11.5,
        leading=16,
        alignment=TA_CENTER,
        textColor=PALETTE["slate"],
        spaceAfter=6,
    )
    author = ParagraphStyle(
        "GuideAuthor",
        parent=base,
        fontName=FONTS["body_bold"],
        fontSize=11.2,
        leading=15,
        alignment=TA_CENTER,
        textColor=PALETTE["gold"],
        spaceAfter=16,
    )
    h1 = ParagraphStyle(
        "GuideH1",
        parent=base,
        fontName=FONTS["display_bold"],
        fontSize=15.5,
        leading=19,
        textColor=colors.white,
        backColor=PALETTE["navy"],
        borderPadding=(7, 11, 7),
        spaceBefore=18,
        spaceAfter=10,
    )
    h2 = ParagraphStyle(
        "GuideH2",
        parent=base,
        fontName=FONTS["display_bold"],
        fontSize=13.2,
        leading=17,
        textColor=PALETTE["blue"],
        spaceBefore=12,
        spaceAfter=5,
    )
    h3 = ParagraphStyle(
        "GuideH3",
        parent=base,
        fontName=FONTS["display_bold"],
        fontSize=11.4,
        leading=15,
        textColor=PALETTE["gold"],
        spaceBefore=8,
        spaceAfter=3,
    )
    bullet = ParagraphStyle(
        "GuideBullet",
        parent=base,
        leftIndent=18,
        firstLineIndent=-10,
        bulletIndent=2,
        spaceAfter=4,
    )
    note = ParagraphStyle(
        "GuideNote",
        parent=base,
        backColor=PALETTE["sky"],
        borderColor=colors.HexColor("#bfd8f5"),
        borderWidth=0.7,
        borderPadding=8,
        leftIndent=2,
        rightIndent=2,
        spaceBefore=3,
        spaceAfter=10,
    )
    tip = ParagraphStyle(
        "GuideTip",
        parent=base,
        backColor=PALETTE["mint"],
        borderColor=colors.HexColor("#b9e3cb"),
        borderWidth=0.7,
        borderPadding=8,
        leftIndent=2,
        rightIndent=2,
        spaceBefore=3,
        spaceAfter=10,
    )
    warning = ParagraphStyle(
        "GuideWarning",
        parent=base,
        backColor=PALETTE["rose"],
        borderColor=colors.HexColor("#f0b9b1"),
        borderWidth=0.7,
        borderPadding=8,
        leftIndent=2,
        rightIndent=2,
        spaceBefore=3,
        spaceAfter=10,
    )
    code = ParagraphStyle(
        "GuideCode",
        parent=base,
        fontName=FONTS["code"],
        fontSize=9.1,
        leading=12.3,
        backColor=PALETTE["sand"],
        borderColor=colors.HexColor("#ddccb4"),
        borderWidth=0.7,
        borderPadding=8,
        textColor=colors.HexColor("#1f2937"),
        leftIndent=6,
        rightIndent=6,
        spaceBefore=4,
        spaceAfter=10,
    )

    return {
        "base": base,
        "title": title,
        "subtitle": subtitle,
        "author": author,
        "h1": h1,
        "h2": h2,
        "h3": h3,
        "bullet": bullet,
        "note": note,
        "tip": tip,
        "warning": warning,
        "code": code,
    }


def split_blocks(text):
    lines = text.replace("\r\n", "\n").replace("\r", "\n").split("\n")
    blocks = []
    current = []
    in_code = False
    code_lines = []

    for line in lines:
        if line.strip().startswith("```"):
            if in_code:
                blocks.append(("code", "\n".join(code_lines).strip("\n")))
                code_lines = []
                in_code = False
            else:
                if current:
                    blocks.append(("text", "\n".join(current).strip()))
                    current = []
                in_code = True
            continue

        if in_code:
            code_lines.append(line)
            continue

        if not line.strip():
            if current:
                blocks.append(("text", "\n".join(current).strip()))
                current = []
            continue

        current.append(line)

    if current:
        blocks.append(("text", "\n".join(current).strip()))

    return blocks


def inline_markup(text):
    marked = escape(text)
    marked = re.sub(r"\*\*(.+?)\*\*", r"<b>\1</b>", marked)
    marked = re.sub(
        r"`([^`]+)`",
        lambda m: f'<font name="{FONTS["code"]}" color="#0f3d5e">{m.group(1)}</font>',
        marked,
    )
    return marked.replace("\n", "<br/>")


def paragraph(text, style):
    return Paragraph(inline_markup(text), style)


def draw_common_frame(canvas, doc):
    width, height = doc.pagesize
    canvas.saveState()
    canvas.setStrokeColor(PALETTE["line"])
    canvas.setLineWidth(0.7)
    canvas.line(doc.leftMargin, 0.66 * inch, width - doc.rightMargin, 0.66 * inch)
    canvas.setFont(FONTS["display"], 8.2)
    canvas.setFillColor(PALETTE["slate"])
    canvas.drawString(doc.leftMargin, 0.45 * inch, "Guía de cálculo de precios del concreto")
    canvas.drawRightString(width - doc.rightMargin, 0.45 * inch, f"Página {canvas.getPageNumber()}")
    canvas.restoreState()


def on_first_page(canvas, doc):
    width, height = doc.pagesize
    canvas.saveState()
    canvas.setFillColor(PALETTE["navy"])
    canvas.rect(0, height - 1.45 * inch, width, 1.45 * inch, fill=1, stroke=0)
    canvas.setFillColor(colors.HexColor("#d9e9f5"))
    canvas.circle(width - 0.9 * inch, height - 0.55 * inch, 0.22 * inch, fill=1, stroke=0)
    canvas.setFillColor(colors.HexColor("#f3d5a2"))
    canvas.circle(width - 1.35 * inch, height - 0.95 * inch, 0.15 * inch, fill=1, stroke=0)
    canvas.setFillColor(colors.HexColor("#e8f0f6"))
    canvas.roundRect(0.8 * inch, 1.0 * inch, width - 1.6 * inch, 0.28 * inch, 0.12 * inch, fill=1, stroke=0)
    canvas.restoreState()
    draw_common_frame(canvas, doc)


def on_later_pages(canvas, doc):
    width, height = doc.pagesize
    canvas.saveState()
    canvas.setFillColor(PALETTE["navy"])
    canvas.rect(0, height - 0.38 * inch, width, 0.38 * inch, fill=1, stroke=0)
    canvas.restoreState()
    draw_common_frame(canvas, doc)


def should_start_new_page(heading):
    return heading.startswith("Sesión ") or heading == "ADMIN global" or heading.startswith("Apéndice ")


def build_story():
    styles = build_styles()
    story = []
    blocks = split_blocks(SOURCE.read_text(encoding="utf-8"))
    cover_done = False
    first_major_heading = True

    for kind, block in blocks:
        if kind == "code":
            story.append(Preformatted(block, styles["code"]))
            continue

        if block.startswith("# "):
            title_txt = block[2:].strip()
            story.append(Spacer(1, 1.35 * inch))
            story.append(Paragraph(inline_markup(title_txt), styles["title"]))
            story.append(Paragraph("Explicación clara del cálculo de MP, costo concreto y precios con y sin IVA", styles["subtitle"]))
            story.append(HRFlowable(width="40%", thickness=1.2, color=PALETTE["gold"], hAlign="CENTER"))
            story.append(Spacer(1, 0.15 * inch))
            cover_done = True
            continue

        lines = block.split("\n")

        if len(lines) == 1 and lines[0].startswith("Creada por "):
            story.append(Paragraph(inline_markup(lines[0]), styles["author"]))
            story.append(Spacer(1, 0.2 * inch))
            continue

        if block.startswith("## "):
            heading = block[3:].strip()
            if cover_done and not first_major_heading and should_start_new_page(heading):
                story.append(PageBreak())
            story.append(Paragraph(inline_markup(heading), styles["h1"]))
            first_major_heading = False
            continue

        if block.startswith("### "):
            story.append(Paragraph(inline_markup(block[4:].strip()), styles["h2"]))
            continue

        if len(lines) == 1 and lines[0].startswith("#### "):
            story.append(Paragraph(inline_markup(lines[0][5:].strip()), styles["h3"]))
            continue

        if all(line.startswith("- ") for line in lines):
            for line in lines:
                story.append(Paragraph(inline_markup(line[2:].strip()), styles["bullet"], bulletText="•"))
            continue

        if lines[0].startswith("Nota:"):
            story.append(paragraph(block, styles["note"]))
            continue

        if lines[0].startswith("Consejo:"):
            story.append(paragraph(block, styles["tip"]))
            continue

        if lines[0].startswith("Cuidado:") or lines[0].startswith("Importante:"):
            story.append(paragraph(block, styles["warning"]))
            continue

        if all(re.match(r"^\d+\.", line.strip()) for line in lines):
            for line in lines:
                num, rest = line.split(".", 1)
                story.append(Paragraph(inline_markup(rest.strip()), styles["bullet"], bulletText=f"{num}."))
            continue

        joined = " ".join(line.strip() for line in lines if line.strip())
        story.append(paragraph(joined, styles["base"]))

    return story


def main():
    doc = SimpleDocTemplate(
        str(OUTPUT),
        pagesize=letter,
        leftMargin=0.86 * inch,
        rightMargin=0.86 * inch,
        topMargin=0.9 * inch,
        bottomMargin=0.9 * inch,
        title="Guía de cálculo de precios del concreto",
        author="Jonathan de Leon Luna",
        subject="Manual de cálculo de MP, costo concreto y precios con y sin IVA",
    )
    doc.build(build_story(), onFirstPage=on_first_page, onLaterPages=on_later_pages)
    print(f"PDF generado: {OUTPUT}")


if __name__ == "__main__":
    main()
