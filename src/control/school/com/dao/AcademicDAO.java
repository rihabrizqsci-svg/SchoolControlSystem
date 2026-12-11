package control.school.com.dao;

import control.school.com.model.academic.AcademicYear;
import control.school.com.model.academic.Term;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * واجهة (Interface) الوصول إلى جداول السنوات الدراسية {@code AcademicYears} والفصول {@code SchoolTerms}.
 * <p>التنفيذ الفعلي على SQL Server في {@link control.school.com.dao.impl.AcademicDAOImpl}.</p>
 */
// OOP: Interface — عقد طبقة الوصول للبيانات
public interface AcademicDAO {

    /** @return كل السنوات الدراسية (الأحدث أولاً) */
    List<AcademicYear> findYears() throws SQLException;

    /** @return {@code true} إذا كانت السنة موجودة */
    boolean yearExists(String name) throws SQLException;

    /** يضيف سنة دراسية ويرجع رقمها. */
    int insertYear(String name) throws SQLException;

    /** يحذف سنة دراسية (بعد التأكد أنها بلا فصول). */
    void deleteYear(int yearId) throws SQLException;

    /** @return فصول سنة معينة */
    List<Term> findTerms(int yearId) throws SQLException;

    /** @return كل الفصول في كل السنوات (الأحدث أولاً) */
    List<Term> findAllTerms() throws SQLException;

    /** @return الفصل الحالي، أو {@code null} إذا لم يُحدد */
    Term findCurrentTerm() throws SQLException;

    /** يضيف فصلاً لسنة ويرجع رقمه. */
    int insertTerm(int yearId, int termNo, LocalDate start, LocalDate end) throws SQLException;

    /** يعدّل تاريخي بداية ونهاية الفصل. */
    void updateTermDates(int termId, LocalDate start, LocalDate end) throws SQLException;

    /** يجعل هذا الفصل (وسنته) هو الحالي، ويلغي غيره. */
    void setCurrentTerm(int termId) throws SQLException;

    /** @return عدد الدرجات وسجلات الحضور المرتبطة بالفصل */
    int countTermData(int termId) throws SQLException;

    /** يحذف فصلاً (بعد التأكد أنه بلا بيانات). */
    void deleteTerm(int termId) throws SQLException;
}
