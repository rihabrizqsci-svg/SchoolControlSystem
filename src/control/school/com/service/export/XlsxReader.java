package control.school.com.service.export;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * قارئ ملفات Excel (.xlsx) بسيط بدون مكتبات خارجية: يقرأ الورقة الأولى كجدول نصوص.
 * <p>ملف xlsx هو ملف ZIP فيه ملفات XML، فنقرأ النصوص المشتركة (sharedStrings) وخلايا الورقة الأولى.</p>
 */
public final class XlsxReader {

    private XlsxReader() {
    }

    /**
     * @param file ملف Excel
     * @return صفوف الورقة الأولى (كل صف قائمة نصوص، والخلايا الفارغة نص فارغ)
     * @throws IOException إذا لم يكن الملف xlsx صحيحاً
     */
    public static List<List<String>> readFirstSheet(Path file) throws IOException {
        Map<String, byte[]> parts = new HashMap<>();
        try (InputStream in = Files.newInputStream(file); ZipInputStream zip = new ZipInputStream(in)) {
            ZipEntry e;
            while ((e = zip.getNextEntry()) != null) {
                String n = e.getName();
                if (n.equals("xl/sharedStrings.xml") || n.equals("xl/workbook.xml")
                        || n.equals("xl/_rels/workbook.xml.rels") || n.startsWith("xl/worksheets/sheet")) {
                    parts.put(n, zip.readAllBytes());
                }
            }
        } catch (IOException ex) {
            throw new IOException("الملف ليس ملف Excel صحيحاً (.xlsx)", ex);
        }
        try {
            DocumentBuilder db = builder();
            // النصوص المشتركة
            List<String> shared = new ArrayList<>();
            if (parts.containsKey("xl/sharedStrings.xml")) {
                NodeList si = parse(db, parts.get("xl/sharedStrings.xml")).getElementsByTagNameNS("*", "si");
                for (int i = 0; i < si.getLength(); i++) shared.add(texts((Element) si.item(i)));
            }
            // مسار الورقة الأولى
            String sheetPath = "xl/worksheets/sheet1.xml";
            if (parts.containsKey("xl/workbook.xml") && parts.containsKey("xl/_rels/workbook.xml.rels")) {
                Element first = (Element) parse(db, parts.get("xl/workbook.xml")).getElementsByTagNameNS("*", "sheet").item(0);
                String rid = first == null ? null : first.getAttributeNS(
                        "http://schemas.openxmlformats.org/officeDocument/2006/relationships", "id");
                NodeList rels = parse(db, parts.get("xl/_rels/workbook.xml.rels")).getElementsByTagNameNS("*", "Relationship");
                for (int i = 0; i < rels.getLength(); i++) {
                    Element r = (Element) rels.item(i);
                    if (r.getAttribute("Id").equals(rid)) {
                        String t = r.getAttribute("Target");
                        sheetPath = t.startsWith("/") ? t.substring(1) : "xl/" + t;
                    }
                }
            }
            byte[] sheet = parts.get(sheetPath);
            if (sheet == null) throw new IOException("لم يتم العثور على ورقة في الملف");
            List<List<String>> rows = new ArrayList<>();
            NodeList rowNodes = parse(db, sheet).getElementsByTagNameNS("*", "row");
            for (int i = 0; i < rowNodes.getLength(); i++) {
                Element row = (Element) rowNodes.item(i);
                int rowNo = row.hasAttribute("r") ? Integer.parseInt(row.getAttribute("r")) : rows.size() + 1;
                while (rows.size() < rowNo - 1) rows.add(new ArrayList<>());   // صفوف فارغة
                List<String> cells = new ArrayList<>();
                NodeList cs = row.getElementsByTagNameNS("*", "c");
                for (int j = 0; j < cs.getLength(); j++) {
                    Element c = (Element) cs.item(j);
                    int col = c.hasAttribute("r") ? column(c.getAttribute("r")) : cells.size();
                    while (cells.size() < col) cells.add("");
                    cells.add(value(c, shared));
                }
                rows.add(cells);
            }
            return rows;
        } catch (IOException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IOException("تعذرت قراءة ملف Excel: " + ex.getMessage(), ex);
        }
    }

    private static DocumentBuilder builder() throws Exception {
        DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
        f.setNamespaceAware(true);
        f.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        f.setExpandEntityReferences(false);
        return f.newDocumentBuilder();
    }

    private static Document parse(DocumentBuilder db, byte[] xml) throws Exception {
        return db.parse(new ByteArrayInputStream(xml));
    }

    // كل نصوص <t> داخل العنصر
    private static String texts(Element e) {
        StringBuilder sb = new StringBuilder();
        NodeList ts = e.getElementsByTagNameNS("*", "t");
        for (int i = 0; i < ts.getLength(); i++) sb.append(ts.item(i).getTextContent());
        return sb.toString();
    }

    private static String value(Element c, List<String> shared) {
        String type = c.getAttribute("t");
        if ("inlineStr".equals(type)) return texts(c).trim();
        NodeList v = c.getElementsByTagNameNS("*", "v");
        String raw = v.getLength() == 0 ? "" : v.item(0).getTextContent();
        if ("s".equals(type) && !raw.isEmpty()) return shared.get(Integer.parseInt(raw)).trim();
        if (raw.matches("-?\\d+\\.0+")) raw = raw.substring(0, raw.indexOf('.'));   // 12.0 ← 12
        return raw.trim();
    }

    // B3 ← 1 (العمود الثاني، يبدأ العد من صفر)
    private static int column(String ref) {
        int n = 0;
        for (char ch : ref.toCharArray()) {
            if (!Character.isLetter(ch)) break;
            n = n * 26 + (Character.toUpperCase(ch) - 'A' + 1);
        }
        return n - 1;
    }
}
