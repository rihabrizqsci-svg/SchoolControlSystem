package control.school.com.ui.common;

import control.school.com.service.export.XlsxWorkbook;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.util.List;

/**
 * تصدير أي جدول بسيط إلى ملف Excel (.xlsx) مع اختيار مكان الحفظ وعرض فتحه.
 */
public final class TableExport {

    private TableExport() {
    }

    /**
     * @param title    عنوان الورقة
     * @param headers  أسماء الأعمدة
     * @param widths   عرض الأعمدة
     * @param rows     الصفوف (الأرقام تُحفظ كأرقام)
     * @param fileName اسم الملف المقترح بدون امتداد
     */
    public static void toExcel(Component parent, String title, String[] headers, double[] widths,
                               List<String[]> rows, String fileName) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("حفظ كملف Excel");
        chooser.setFileFilter(new FileNameExtensionFilter("ملف Excel (*.xlsx)", "xlsx"));
        chooser.setSelectedFile(new File(fileName.replaceAll("[\\\\/:*?\"<>|]", "-") + ".xlsx"));
        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) return;
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".xlsx")) file = new File(file.getParentFile(), file.getName() + ".xlsx");
        try {
            XlsxWorkbook book = new XlsxWorkbook();
            XlsxWorkbook.Sheet sh = book.addSheet(title);
            sh.text(1, 1, UITheme.SCHOOL_NAME + " — " + title, XlsxWorkbook.Style.TITLE).merge(1, 1, 1, headers.length).height(1, 28);
            for (int c = 0; c < headers.length; c++) {
                sh.text(3, c + 1, headers[c], XlsxWorkbook.Style.HEADER);
                sh.width(c + 1, c < widths.length ? widths[c] : 14);
            }
            int r = 4;
            for (String[] row : rows) {
                for (int c = 0; c < row.length; c++) {
                    String v = row[c] == null ? "" : row[c];
                    if (v.matches("-?\\d+(\\.\\d+)?")) sh.number(r, c + 1, Double.parseDouble(v), XlsxWorkbook.Style.NUMBER);
                    else sh.text(r, c + 1, v, XlsxWorkbook.Style.CELL);
                }
                r++;
            }
            book.save(file.toPath());
            if (UITheme.confirm(parent, "تم حفظ الملف:\n" + file.getAbsolutePath() + "\n\nهل تريد فتحه الآن؟")
                    && Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(file);
            }
        } catch (Exception e) {
            UITheme.error(parent, "تعذر حفظ الملف (ربما هو مفتوح في Excel):\n" + e.getMessage());
        }
    }
}
