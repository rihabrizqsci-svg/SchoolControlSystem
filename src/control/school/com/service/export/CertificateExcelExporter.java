package control.school.com.service.export;

import control.school.com.model.academic.CertificateData;
import control.school.com.model.user.Student;
import control.school.com.ui.common.UITheme;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * تصدير شهادات الطلاب إلى ملف Excel (.xlsx):
 * <ul>
 *   <li>ورقة "كشف النتائج" فيها كل الطلاب ومجموع كل مادة والنسبة والتقدير والترتيب (عند تصدير أكثر من شهادة).</li>
 *   <li>ورقة لكل طالب فيها شهادته كاملة جاهزة للطباعة من Excel.</li>
 * </ul>
 */
// OOP: Interface — CertificateExcelExporter يطبق الواجهة Exporter
public class CertificateExcelExporter implements Exporter<List<? extends CertificateData>> {

    private static final String SCHOOL = UITheme.SCHOOL_NAME + " — نظام الكنترول المدرسي";
    private static final int COLS = 8;

    @Override
    public String extension() {
        return "xlsx";
    }

    @Override
    public void export(List<? extends CertificateData> certificates, Path file) throws IOException {
        XlsxWorkbook book = new XlsxWorkbook();
        if (certificates.size() > 1) {
            writeSummary(book.addSheet("كشف النتائج").landscape(), certificates);
        }
        for (CertificateData c : certificates) {
            writeCertificate(book.addSheet(c.getStudent().getFullName()), c);
        }
        book.save(file);
    }

    // كشف نتائج الصف
    private void writeSummary(XlsxWorkbook.Sheet sh, List<? extends CertificateData> list) {
        Set<String> subjects = new LinkedHashSet<>();
        for (CertificateData c : list) subjects.addAll(c.getSubjectTotals().keySet());
        List<String> cols = new ArrayList<>(List.of("الترتيب", "رقم القيد", "اسم الطالب"));
        cols.addAll(subjects);
        cols.addAll(List.of("المجموع", "النسبة", "التقدير", "النتيجة"));
        int n = cols.size();

        CertificateData first = list.get(0);
        sh.text(1, 1, SCHOOL, XlsxWorkbook.Style.TITLE).merge(1, 1, 1, n).height(1, 28);
        sh.text(2, 1, "كشف نتائج " + first.getStudent().getGradeLevel() + " — " + first.getPeriodName() + " — العام الدراسي " + first.getAcademicYear(),
                XlsxWorkbook.Style.SUBTITLE).merge(2, 1, 2, n).height(2, 22);

        int row = 4;
        for (int i = 0; i < n; i++) {
            sh.text(row, i + 1, cols.get(i), XlsxWorkbook.Style.HEADER);
            sh.width(i + 1, i == 2 ? 24 : (i < 2 ? 13 : 12));
        }
        sh.height(row, 30);
        for (CertificateData c : list) {
            row++;
            int col = 1;
            if (c.getRank() > 0) sh.number(row, col++, c.getRank(), XlsxWorkbook.Style.CELL);
            else sh.text(row, col++, "—", XlsxWorkbook.Style.CELL);
            sh.text(row, col++, c.getStudent().getStudentId(), XlsxWorkbook.Style.CELL);
            sh.text(row, col++, c.getStudent().getFullName(), XlsxWorkbook.Style.CELL);
            for (String subject : subjects) {
                Double v = c.getSubjectTotals().get(subject);
                if (v == null) sh.text(row, col++, "—", XlsxWorkbook.Style.CELL);
                else sh.number(row, col++, v, XlsxWorkbook.Style.NUMBER);
            }
            sh.number(row, col++, c.getTotal(), XlsxWorkbook.Style.BOLD_CELL);
            sh.number(row, col++, c.getPercentage(), XlsxWorkbook.Style.PERCENT);
            sh.text(row, col++, c.getBand(), XlsxWorkbook.Style.CELL);
            sh.text(row, col, c.getResultText(), resultStyle(c));
        }
    }

    private static XlsxWorkbook.Style resultStyle(CertificateData c) {
        if (c.isPassed()) return XlsxWorkbook.Style.PASS;
        return c.isComplete() ? XlsxWorkbook.Style.FAIL : XlsxWorkbook.Style.CELL;
    }

    // شهادة طالب واحد
    private void writeCertificate(XlsxWorkbook.Sheet sh, CertificateData c) {
        Student s = c.getStudent();
        double[] widths = {6, 22, 13, 13, 13, 13, 12, 12};
        for (int i = 0; i < widths.length; i++) sh.width(i + 1, widths[i]);

        sh.text(1, 1, SCHOOL, XlsxWorkbook.Style.SUBTITLE).merge(1, 1, 1, COLS);
        sh.text(2, 1, "شهادة نتيجة طالب", XlsxWorkbook.Style.TITLE).merge(2, 1, 2, COLS).height(2, 30);
        sh.text(3, 1, c.getPeriodName() + " — العام الدراسي " + c.getAcademicYear(), XlsxWorkbook.Style.SUBTITLE).merge(3, 1, 3, COLS);

        // بيانات الطالب: (عنوان، قيمة) × 2 في كل صف
        String rank = c.getRank() > 0 ? c.getRank() + " من " + c.getClassSize() : "—";
        String[][] info = {
                {"اسم الطالب", s.getFullName(), "رقم القيد", s.getStudentId()},
                {"الصف", s.getGradeLevel(), "التخصص", s.getMajor()},
                {"الترتيب في الصف", rank, "تاريخ الإصدار", c.getIssueDate().toString()}
        };
        int row = 5;
        for (String[] line : info) {
            sh.text(row, 1, line[0], XlsxWorkbook.Style.LABEL).merge(row, 1, row, 2);
            sh.blank(row, 2, XlsxWorkbook.Style.LABEL);
            sh.text(row, 3, line[1], XlsxWorkbook.Style.CELL).merge(row, 3, row, 4);
            sh.blank(row, 4, XlsxWorkbook.Style.CELL);
            sh.text(row, 5, line[2], XlsxWorkbook.Style.LABEL).merge(row, 5, row, 6);
            sh.blank(row, 6, XlsxWorkbook.Style.LABEL);
            sh.text(row, 7, line[3], XlsxWorkbook.Style.CELL).merge(row, 7, row, 8);
            sh.blank(row, 8, XlsxWorkbook.Style.CELL);
            sh.height(row, 22);
            row++;
        }

        // جدول المواد (الأعمدة من الشهادة نفسها: فصل أو نهاية العام)
        row++;
        String[] cols = c.getColumns();
        sh.text(row, 1, "م", XlsxWorkbook.Style.HEADER);
        for (int k = 0; k < cols.length; k++) sh.text(row, k + 2, cols[k].replace("\n", " "), XlsxWorkbook.Style.HEADER);
        sh.height(row, 30);
        int i = 1, statusCol = cols.length - 1, totalCol = c.getTotalColumn();
        for (String[] cells : c.getRows()) {
            row++;
            sh.number(row, 1, i++, XlsxWorkbook.Style.CELL);
            for (int k = 0; k < cells.length; k++) {
                String v = cells[k];
                XlsxWorkbook.Style st = k == statusCol
                        ? ("ناجح".equals(v) ? XlsxWorkbook.Style.PASS : "راسب".equals(v) ? XlsxWorkbook.Style.FAIL : XlsxWorkbook.Style.CELL)
                        : k == totalCol ? XlsxWorkbook.Style.BOLD_CELL : XlsxWorkbook.Style.NUMBER;
                if (k > 0 && k != statusCol && v.matches("-?\\d+(\\.\\d+)?")) sh.number(row, k + 2, Double.parseDouble(v), st);
                else sh.text(row, k + 2, v, k == statusCol ? st : XlsxWorkbook.Style.CELL);
            }
        }
        if (c.getRows().isEmpty()) {
            row++;
            sh.text(row, 1, "لا توجد درجات معتمدة لهذا الطالب", XlsxWorkbook.Style.CELL).merge(row, 1, row, COLS);
        }

        // الملخص
        row += 2;
        sh.text(row, 1, "المجموع الكلي", XlsxWorkbook.Style.LABEL).merge(row, 1, row, 2);
        sh.blank(row, 2, XlsxWorkbook.Style.LABEL);
        sh.number(row, 3, c.getTotal(), XlsxWorkbook.Style.BOLD_CELL);
        sh.text(row, 4, "من " + c.getMaxTotal(), XlsxWorkbook.Style.CELL);
        sh.text(row, 5, "النسبة", XlsxWorkbook.Style.LABEL);
        sh.number(row, 6, c.getPercentage(), XlsxWorkbook.Style.PERCENT);
        sh.text(row, 7, "التقدير", XlsxWorkbook.Style.LABEL);
        sh.text(row, 8, c.getBand(), XlsxWorkbook.Style.CELL);
        sh.height(row, 22);
        row++;
        sh.text(row, 1, "النتيجة النهائية", XlsxWorkbook.Style.LABEL).merge(row, 1, row, 2);
        sh.blank(row, 2, XlsxWorkbook.Style.LABEL);
        sh.text(row, 3, c.getResultText(), resultStyle(c)).merge(row, 3, row, 8);
        for (int k = 4; k <= 8; k++) sh.blank(row, k, resultStyle(c));
        sh.height(row, 24);
        if (!c.getFailedSubjects().isEmpty()) {
            row++;
            sh.text(row, 1, "مواد الرسوب", XlsxWorkbook.Style.LABEL).merge(row, 1, row, 2);
            sh.blank(row, 2, XlsxWorkbook.Style.LABEL);
            sh.text(row, 3, String.join("، ", c.getFailedSubjects()), XlsxWorkbook.Style.FAIL).merge(row, 3, row, 8);
            for (int k = 4; k <= 8; k++) sh.blank(row, k, XlsxWorkbook.Style.FAIL);
        }

        // التوقيعات
        row += 3;
        sh.text(row, 1, "رئيس قسم الكنترول", XlsxWorkbook.Style.SUBTITLE).merge(row, 1, row, 3);
        sh.text(row, 6, "مدير المدرسة", XlsxWorkbook.Style.SUBTITLE).merge(row, 6, row, 8);
        row++;
        sh.text(row, 1, "....................................", XlsxWorkbook.Style.NORMAL).merge(row, 1, row, 3);
        sh.text(row, 6, "....................................", XlsxWorkbook.Style.NORMAL).merge(row, 6, row, 8);
    }
}
