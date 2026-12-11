package control.school.com.service;

import control.school.com.model.enums.Role;
import control.school.com.model.exception.ServiceException;
import control.school.com.model.exception.ValidationException;
import control.school.com.model.report.ImportRow;
import control.school.com.model.user.Student;
import control.school.com.model.user.UserAccount;
import control.school.com.service.export.XlsxReader;
import control.school.com.service.export.XlsxWorkbook;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * استيراد الطلاب من ملف Excel: قراءة الملف، وفحص كل سطر، ثم حفظ السطور السليمة.
 * <p>أعمدة الملف (بهذا الترتيب، والسطر الأول عناوين):
 * رقم القيد، الاسم الكامل، اسم المستخدم، كلمة المرور، الصف، التخصص، ولي الأمر (اختياري).</p>
 */
public class StudentImportService extends BaseService {

    /** عناوين أعمدة نموذج الاستيراد */
    public static final String[] COLUMNS = {"رقم القيد", "الاسم الكامل", "اسم المستخدم", "كلمة المرور", "الصف", "التخصص", "ولي الأمر"};

    /**
     * يقرأ الملف ويفحص كل سطر دون حفظ أي شيء.
     *
     * @throws ValidationException إذا كان الملف فارغاً أو غير صحيح
     */
    public List<ImportRow> preview(Path file) throws ValidationException, ServiceException {
        List<List<String>> rows;
        try {
            rows = XlsxReader.readFirstSheet(file);
        } catch (IOException e) {
            throw new ValidationException(e.getMessage());
        }
        if (rows.size() < 2) throw new ValidationException("الملف فارغ. استخدم نموذج الاستيراد واملأ بيانات الطلاب بدءاً من السطر الثاني.");

        Set<String> codes = new HashSet<>(), usernames = new HashSet<>(), guardians = new HashSet<>();
        for (Student s : new StudentService().search()) codes.add(s.getStudentId());
        for (UserAccount u : new UserService().getLoginList()) {
            usernames.add(u.username().toLowerCase());
            if (u.role() == Role.GUARDIAN) guardians.add(u.username());
        }
        Set<String> fileCodes = new HashSet<>(), fileUsers = new HashSet<>();
        List<ImportRow> result = new ArrayList<>();
        for (int i = 1; i < rows.size(); i++) {
            List<String> r = rows.get(i);
            if (r.stream().allMatch(String::isBlank)) continue;   // سطر فارغ
            String code = cell(r, 0), name = cell(r, 1), user = cell(r, 2), pass = cell(r, 3),
                    cls = cell(r, 4), major = cell(r, 5), guardian = cell(r, 6);
            Student s = new Student(user, pass, code, cls, major);
            s.setFullName(name);
            int rowNo = i + 1;
            String error = null;
            if (code.isEmpty() || name.isEmpty() || user.isEmpty() || pass.isEmpty()) {
                error = "رقم القيد والاسم واسم المستخدم وكلمة المرور إجبارية";
            } else if (user.contains(" ")) {
                error = "اسم المستخدم يجب ألا يحتوي على مسافات";
            } else if (pass.length() < UserService.MIN_PASSWORD_LENGTH) {
                error = "كلمة المرور أقل من " + UserService.MIN_PASSWORD_LENGTH + " أحرف";
            } else if (!fileCodes.add(code)) {
                error = "رقم القيد مكرر داخل الملف";
            } else if (!fileUsers.add(user.toLowerCase())) {
                error = "اسم المستخدم مكرر داخل الملف";
            } else if (!guardian.isEmpty() && !guardians.contains(guardian)) {
                error = "ولي الأمر \"" + guardian + "\" غير موجود (أضفه أولاً من صفحة المستخدمين)";
            }
            if (error != null) {
                result.add(new ImportRow(rowNo, s, guardian, ImportRow.Status.ERROR, error));
            } else if (codes.contains(code)) {
                result.add(new ImportRow(rowNo, s, guardian, ImportRow.Status.EXISTS, "رقم القيد موجود في النظام، لن يُستورد"));
            } else if (usernames.contains(user.toLowerCase())) {
                result.add(new ImportRow(rowNo, s, guardian, ImportRow.Status.ERROR, "اسم المستخدم مستخدم مسبقاً في النظام"));
            } else {
                result.add(new ImportRow(rowNo, s, guardian, ImportRow.Status.READY, "سيُضاف"));
            }
        }
        return result;
    }

    /**
     * يحفظ السطور الجاهزة فقط.
     *
     * @return عدد الطلاب الذين أُضيفوا
     */
    public int importReady(List<ImportRow> rows) throws ValidationException, ServiceException {
        StudentService service = new StudentService();
        int added = 0;
        for (ImportRow r : rows) {
            if (r.status() != ImportRow.Status.READY) continue;
            service.save(r.student(), true, r.guardian());
            added++;
        }
        AuditService.log("استيراد طلاب من Excel", added + " طالب");
        return added;
    }

    private static String cell(List<String> r, int i) {
        return i < r.size() && r.get(i) != null ? r.get(i).trim() : "";
    }

    /** ينشئ ملف نموذج الاستيراد (عناوين + سطران مثال). */
    public void writeTemplate(Path file) throws IOException {
        XlsxWorkbook book = new XlsxWorkbook();
        XlsxWorkbook.Sheet sh = book.addSheet("الطلاب");
        double[] widths = {14, 24, 16, 14, 14, 12, 16};
        for (int c = 0; c < COLUMNS.length; c++) {
            sh.text(1, c + 1, COLUMNS[c], XlsxWorkbook.Style.HEADER);
            sh.width(c + 1, widths[c]);
        }
        sh.height(1, 26);
        String[][] samples = {
                {"ST-2026-101", "عمر خالد سالم", "student101", "stud123", "الصف الأول", "علمي", "guardian1"},
                {"ST-2026-102", "ريم أحمد علي", "student102", "stud123", "الصف الثاني", "أدبي", ""}};
        for (int r = 0; r < samples.length; r++) {
            for (int c = 0; c < samples[r].length; c++) sh.text(r + 2, c + 1, samples[r][c], XlsxWorkbook.Style.CELL);
        }
        XlsxWorkbook.Sheet help = book.addSheet("تعليمات");
        help.width(1, 90);
        String[] lines = {"تعليمات استيراد الطلاب",
                "1) املأ ورقة \"الطلاب\" بدءاً من السطر الثاني، ولا تغيّر ترتيب الأعمدة.",
                "2) الأعمدة الإجبارية: رقم القيد، الاسم الكامل، اسم المستخدم، كلمة المرور (6 أحرف على الأقل).",
                "3) عمود ولي الأمر اختياري: اكتب اسم مستخدم ولي أمر موجود في النظام.",
                "4) احذف سطري المثال قبل الاستيراد.",
                "5) الطلاب الموجودون مسبقاً (بنفس رقم القيد) لا يُستوردون مرة ثانية."};
        for (int i = 0; i < lines.length; i++) {
            help.text(i + 1, 1, lines[i], i == 0 ? XlsxWorkbook.Style.TITLE : XlsxWorkbook.Style.NORMAL);
        }
        book.save(file);
    }
}
