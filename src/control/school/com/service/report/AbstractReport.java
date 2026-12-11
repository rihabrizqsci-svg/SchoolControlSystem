package control.school.com.service.report;

import control.school.com.dao.DAOFactory;
import control.school.com.dao.StudentDAO;
import control.school.com.model.academic.Term;
import control.school.com.model.exception.ServiceException;
import control.school.com.model.report.ReportTable;
import control.school.com.model.user.Student;
import control.school.com.service.AcademicService;
import control.school.com.service.BaseService;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * الكلاس الأب المجرد للتقارير.
 * <p><b>نمط التصميم Template Method:</b> الدالة {@link #generate()} تحدد خطوات إنتاج أي تقرير
 * (جلب الصفوف ثم بناء الملخص ثم تجميع الجدول)، وكل تقرير فرعي يعيد تعريف الخطوات المتغيرة فقط:
 * {@link #columns()} و {@link #buildRows()} و {@link #buildSummary(List)}.</p>
 */
// Design Pattern: Template Method + OOP: Abstraction / Inheritance / Interface
public abstract class AbstractReport extends BaseService implements Report {

    /** الفصل الدراسي للتقرير (الفصل الحالي)، أو {@code null} لكل الفصول */
    protected Integer termId;

    /** طبقة الوصول لبيانات الطلاب، متاحة لكل التقارير */
    protected final StudentDAO studentDAO = DAOFactory.getStudentDAO();

    /** @return أسماء الأعمدة */
    protected abstract String[] columns();

    /** @return صفوف التقرير */
    protected abstract List<Object[]> buildRows() throws SQLException;

    /** @return سطر الملخص */
    protected abstract String buildSummary(List<Object[]> rows);

    @Override
    public final ReportTable generate() throws ServiceException {
        Term term = new AcademicService().getCurrentTerm();
        termId = term == null ? null : term.id();
        List<Object[]> rows = execute(this::buildRows);
        String title = getTitle() + (term == null ? "" : " — " + term.fullName());
        return new ReportTable(title, columns(), rows, buildSummary(rows), LocalDateTime.now());
    }

    /** @return كل الطلاب مفهرسين برقم القيد */
    protected Map<String, Student> studentsByCode() throws SQLException {
        Map<String, Student> map = new LinkedHashMap<>();
        for (Student s : studentDAO.search("")) map.put(s.getStudentId(), s);
        return map;
    }

    /** يقرب الرقم لمنزلة عشرية واحدة. */
    protected static double round1(double v) {
        return Math.round(v * 10) / 10.0;
    }

    @Override
    public String toString() {
        return getTitle();
    }
}
