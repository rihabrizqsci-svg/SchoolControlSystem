package control.school.com.service.export;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * كاتب ملفات Excel (.xlsx) بسيط بدون أي مكتبة خارجية.
 * <p>ملف xlsx هو ملف ZIP يحتوي ملفات XML (معيار Office Open XML)،
 * وهذا الكلاس يكتب هذه الملفات مباشرة: أوراق من اليمين لليسار، وتنسيقات، ودمج خلايا.</p>
 */
public class XlsxWorkbook {

    /** أنواع تنسيق الخلايا (رقم كل نوع = ترتيبه في styles.xml) */
    public enum Style {
        NORMAL, TITLE, HEADER, CELL, NUMBER, LABEL, PASS, FAIL, SUBTITLE, PERCENT, BOLD_CELL
    }

    private final List<Sheet> sheets = new ArrayList<>();

    /**
     * يضيف ورقة جديدة.
     *
     * @param name اسم الورقة (يُختصر إلى 31 حرفاً وتُحذف الرموز غير المسموحة)
     * @return الورقة
     */
    public Sheet addSheet(String name) {
        String clean = name.replaceAll("[\\\\/?*\\[\\]:]", "-");
        if (clean.length() > 31) clean = clean.substring(0, 31);
        String unique = clean;
        int n = 2;
        while (hasSheet(unique)) {
            String suffix = " (" + n++ + ")";
            unique = (clean.length() + suffix.length() > 31 ? clean.substring(0, 31 - suffix.length()) : clean) + suffix;
        }
        Sheet s = new Sheet(unique);
        sheets.add(s);
        return s;
    }

    private boolean hasSheet(String name) {
        for (Sheet s : sheets) if (s.name.equalsIgnoreCase(name)) return true;
        return false;
    }

    /** ورقة عمل داخل الملف. */
    public static class Sheet {
        private final String name;
        private final Map<Integer, Map<Integer, String>> rows = new TreeMap<>(); // صف ← عمود ← XML الخلية
        private final List<String> merges = new ArrayList<>();
        private final Map<Integer, Double> widths = new TreeMap<>();
        private final Map<Integer, Double> heights = new TreeMap<>();
        private boolean landscape;

        private Sheet(String name) {
            this.name = name;
        }

        /** خلية نصية (الصف والعمود يبدآن من 1). */
        public Sheet text(int row, int col, String value, Style style) {
            String v = value == null ? "" : escape(value);
            put(row, col, "<c r=\"" + ref(row, col) + "\" s=\"" + style.ordinal() + "\" t=\"inlineStr\"><is><t xml:space=\"preserve\">"
                    + v + "</t></is></c>");
            return this;
        }

        /** خلية رقمية (تبقى رقماً في Excel ويمكن الحساب عليها). */
        public Sheet number(int row, int col, double value, Style style) {
            put(row, col, "<c r=\"" + ref(row, col) + "\" s=\"" + style.ordinal() + "\"><v>"
                    + String.format(Locale.ROOT, "%s", round(value)) + "</v></c>");
            return this;
        }

        /** خلية فارغة بتنسيق (لإظهار الحدود). */
        public Sheet blank(int row, int col, Style style) {
            put(row, col, "<c r=\"" + ref(row, col) + "\" s=\"" + style.ordinal() + "\"/>");
            return this;
        }

        /** يدمج خلايا من (r1,c1) إلى (r2,c2). */
        public Sheet merge(int r1, int c1, int r2, int c2) {
            merges.add(ref(r1, c1) + ":" + ref(r2, c2));
            return this;
        }

        /** عرض العمود بعدد الأحرف. */
        public Sheet width(int col, double chars) {
            widths.put(col, chars);
            return this;
        }

        /** طباعة الورقة بالعرض (Landscape). */
        public Sheet landscape() {
            landscape = true;
            return this;
        }

        /** ارتفاع الصف بالنقاط. */
        public Sheet height(int row, double points) {
            heights.put(row, points);
            return this;
        }

        private void put(int row, int col, String xml) {
            rows.computeIfAbsent(row, k -> new TreeMap<>()).put(col, xml);
        }

        private static double round(double v) {
            return Math.round(v * 100.0) / 100.0;
        }

        private String toXml() {
            StringBuilder sb = new StringBuilder();
            sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>")
              .append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" ")
              .append("xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">")
              .append("<sheetPr><pageSetUpPr fitToPage=\"1\"/></sheetPr>")
              .append("<sheetViews><sheetView workbookViewId=\"0\" rightToLeft=\"1\" showGridLines=\"0\"/></sheetViews>")
              .append("<sheetFormatPr defaultRowHeight=\"18\"/>");
            if (!widths.isEmpty()) {
                sb.append("<cols>");
                widths.forEach((c, w) -> sb.append("<col min=\"").append(c).append("\" max=\"").append(c)
                        .append("\" width=\"").append(w).append("\" customWidth=\"1\"/>"));
                sb.append("</cols>");
            }
            sb.append("<sheetData>");
            for (Map.Entry<Integer, Map<Integer, String>> r : rows.entrySet()) {
                sb.append("<row r=\"").append(r.getKey()).append('"');
                Double h = heights.get(r.getKey());
                if (h != null) sb.append(" ht=\"").append(h).append("\" customHeight=\"1\"");
                sb.append('>');
                r.getValue().values().forEach(sb::append);
                sb.append("</row>");
            }
            sb.append("</sheetData>");
            if (!merges.isEmpty()) {
                sb.append("<mergeCells count=\"").append(merges.size()).append("\">");
                for (String m : merges) sb.append("<mergeCell ref=\"").append(m).append("\"/>");
                sb.append("</mergeCells>");
            }
            sb.append("<pageMargins left=\"0.5\" right=\"0.5\" top=\"0.6\" bottom=\"0.6\" header=\"0.3\" footer=\"0.3\"/>")
              .append("<pageSetup paperSize=\"9\" orientation=\"" + (landscape ? "landscape" : "portrait") + "\" fitToWidth=\"1\" fitToHeight=\"0\"/>")
              .append("</worksheet>");
            return sb.toString();
        }
    }

    /** @return مرجع الخلية مثل B3 */
    static String ref(int row, int col) {
        StringBuilder letters = new StringBuilder();
        int c = col;
        while (c > 0) {
            int m = (c - 1) % 26;
            letters.insert(0, (char) ('A' + m));
            c = (c - 1) / 26;
        }
        return letters.toString() + row;
    }

    static String escape(String s) {
        StringBuilder sb = new StringBuilder();
        for (char ch : s.toCharArray()) {
            switch (ch) {
                case '&' -> sb.append("&amp;");
                case '<' -> sb.append("&lt;");
                case '>' -> sb.append("&gt;");
                case '"' -> sb.append("&quot;");
                default -> {
                    if (ch >= 0x20 || ch == '\n' || ch == '\t') sb.append(ch);
                }
            }
        }
        return sb.toString();
    }

    /**
     * يحفظ الملف.
     *
     * @param file المسار
     * @throws IOException عند فشل الكتابة
     */
    public void save(Path file) throws IOException {
        if (sheets.isEmpty()) addSheet("Sheet1");
        try (OutputStream out = Files.newOutputStream(file); ZipOutputStream zip = new ZipOutputStream(out)) {
            entry(zip, "[Content_Types].xml", contentTypes());
            entry(zip, "_rels/.rels", "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                    + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                    + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/>"
                    + "</Relationships>");
            entry(zip, "xl/workbook.xml", workbook());
            entry(zip, "xl/_rels/workbook.xml.rels", workbookRels());
            entry(zip, "xl/styles.xml", STYLES);
            for (int i = 0; i < sheets.size(); i++) {
                entry(zip, "xl/worksheets/sheet" + (i + 1) + ".xml", sheets.get(i).toXml());
            }
        }
    }

    private static void entry(ZipOutputStream zip, String name, String content) throws IOException {
        zip.putNextEntry(new ZipEntry(name));
        zip.write(content.getBytes(StandardCharsets.UTF_8));
        zip.closeEntry();
    }

    private String contentTypes() {
        StringBuilder sb = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">"
                + "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>"
                + "<Default Extension=\"xml\" ContentType=\"application/xml\"/>"
                + "<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>"
                + "<Override PartName=\"/xl/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml\"/>");
        for (int i = 1; i <= sheets.size(); i++) {
            sb.append("<Override PartName=\"/xl/worksheets/sheet").append(i)
              .append(".xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>");
        }
        return sb.append("</Types>").toString();
    }

    private String workbook() {
        StringBuilder sb = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" "
                + "xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">"
                + "<workbookPr/><bookViews><workbookView/></bookViews><sheets>");
        for (int i = 0; i < sheets.size(); i++) {
            sb.append("<sheet name=\"").append(escape(sheets.get(i).name)).append("\" sheetId=\"").append(i + 1)
              .append("\" r:id=\"rId").append(i + 1).append("\"/>");
        }
        return sb.append("</sheets></workbook>").toString();
    }

    private String workbookRels() {
        StringBuilder sb = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">");
        for (int i = 0; i < sheets.size(); i++) {
            sb.append("<Relationship Id=\"rId").append(i + 1)
              .append("\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet")
              .append(i + 1).append(".xml\"/>");
        }
        int stylesId = sheets.size() + 1;
        sb.append("<Relationship Id=\"rId").append(stylesId)
          .append("\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\" Target=\"styles.xml\"/>");
        return sb.append("</Relationships>").toString();
    }

    // ترتيب cellXfs يطابق ترتيب Style
    private static final String ALIGN = "<alignment horizontal=\"center\" vertical=\"center\" wrapText=\"1\" readingOrder=\"2\"/>";
    private static final String STYLES = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            + "<styleSheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">"
            + "<numFmts count=\"2\"><numFmt numFmtId=\"164\" formatCode=\"0.0\"/><numFmt numFmtId=\"165\" formatCode=\"0.0&quot;%&quot;\"/></numFmts>"
            + "<fonts count=\"6\">"
            + "<font><sz val=\"11\"/><name val=\"Arial\"/></font>"
            + "<font><b/><sz val=\"11\"/><name val=\"Arial\"/></font>"
            + "<font><b/><sz val=\"16\"/><color rgb=\"FF1F4E79\"/><name val=\"Arial\"/></font>"
            + "<font><b/><sz val=\"11\"/><color rgb=\"FFFFFFFF\"/><name val=\"Arial\"/></font>"
            + "<font><b/><sz val=\"11\"/><color rgb=\"FF2E7D32\"/><name val=\"Arial\"/></font>"
            + "<font><b/><sz val=\"11\"/><color rgb=\"FFC62828\"/><name val=\"Arial\"/></font>"
            + "</fonts>"
            + "<fills count=\"4\"><fill><patternFill patternType=\"none\"/></fill><fill><patternFill patternType=\"gray125\"/></fill>"
            + "<fill><patternFill patternType=\"solid\"><fgColor rgb=\"FF1F4E79\"/><bgColor indexed=\"64\"/></patternFill></fill>"
            + "<fill><patternFill patternType=\"solid\"><fgColor rgb=\"FFEAF1F8\"/><bgColor indexed=\"64\"/></patternFill></fill></fills>"
            + "<borders count=\"2\"><border><left/><right/><top/><bottom/><diagonal/></border>"
            + "<border><left style=\"thin\"><color rgb=\"FF9AA9B8\"/></left><right style=\"thin\"><color rgb=\"FF9AA9B8\"/></right>"
            + "<top style=\"thin\"><color rgb=\"FF9AA9B8\"/></top><bottom style=\"thin\"><color rgb=\"FF9AA9B8\"/></bottom><diagonal/></border></borders>"
            + "<cellStyleXfs count=\"1\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellStyleXfs>"
            + "<cellXfs count=\"11\">"
            + "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyAlignment=\"1\">" + ALIGN + "</xf>"                                  // NORMAL
            + "<xf numFmtId=\"0\" fontId=\"2\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyFont=\"1\" applyAlignment=\"1\">" + ALIGN + "</xf>"                 // TITLE
            + "<xf numFmtId=\"0\" fontId=\"3\" fillId=\"2\" borderId=\"1\" xfId=\"0\" applyFont=\"1\" applyFill=\"1\" applyBorder=\"1\" applyAlignment=\"1\">" + ALIGN + "</xf>" // HEADER
            + "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"1\" xfId=\"0\" applyBorder=\"1\" applyAlignment=\"1\">" + ALIGN + "</xf>"               // CELL
            + "<xf numFmtId=\"164\" fontId=\"0\" fillId=\"0\" borderId=\"1\" xfId=\"0\" applyNumberFormat=\"1\" applyBorder=\"1\" applyAlignment=\"1\">" + ALIGN + "</xf>" // NUMBER
            + "<xf numFmtId=\"0\" fontId=\"1\" fillId=\"3\" borderId=\"1\" xfId=\"0\" applyFont=\"1\" applyFill=\"1\" applyBorder=\"1\" applyAlignment=\"1\">" + ALIGN + "</xf>" // LABEL
            + "<xf numFmtId=\"0\" fontId=\"4\" fillId=\"0\" borderId=\"1\" xfId=\"0\" applyFont=\"1\" applyBorder=\"1\" applyAlignment=\"1\">" + ALIGN + "</xf>" // PASS
            + "<xf numFmtId=\"0\" fontId=\"5\" fillId=\"0\" borderId=\"1\" xfId=\"0\" applyFont=\"1\" applyBorder=\"1\" applyAlignment=\"1\">" + ALIGN + "</xf>" // FAIL
            + "<xf numFmtId=\"0\" fontId=\"1\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyFont=\"1\" applyAlignment=\"1\">" + ALIGN + "</xf>"                 // SUBTITLE
            + "<xf numFmtId=\"165\" fontId=\"1\" fillId=\"0\" borderId=\"1\" xfId=\"0\" applyNumberFormat=\"1\" applyFont=\"1\" applyBorder=\"1\" applyAlignment=\"1\">" + ALIGN + "</xf>" // PERCENT
            + "<xf numFmtId=\"164\" fontId=\"1\" fillId=\"0\" borderId=\"1\" xfId=\"0\" applyNumberFormat=\"1\" applyFont=\"1\" applyBorder=\"1\" applyAlignment=\"1\">" + ALIGN + "</xf>" // BOLD_CELL
            + "</cellXfs><cellStyles count=\"1\"><cellStyle name=\"Normal\" xfId=\"0\" builtinId=\"0\"/></cellStyles>"
            + "</styleSheet>";
}
