package control.school.com.dao;

import control.school.com.model.academic.GradeRecord;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * واجهة (Interface) الوصول إلى جدول الدرجات.
 * <p>كل الدرجات مرتبطة بفصل دراسي ({@code termId}). القيمة {@code null} للفصل تعني "كل الفصول".
 * التنفيذ الفعلي على SQL Server في {@link control.school.com.dao.impl.GradeDAOImpl}.</p>
 */
// OOP: Interface — عقد طبقة الوصول للبيانات (Abstraction): الخدمات لا تعرف تفاصيل SQL
public interface GradeDAO {

    /** @return المفتاح الداخلي للطالب، أو {@code null} إذا لم يوجد */
    Integer findStudentPk(String studentCode) throws SQLException;

    /** @return درجات مادة في فصل */
    List<GradeRecord> findBySubject(String subject, Integer termId) throws SQLException;

    /** @return الدرجات غير المعتمدة في فصل ({@code subject = null} تعني كل المواد) */
    List<GradeRecord> findPending(String subject, Integer termId) throws SQLException;

    /** @return الدرجات المعتمدة لطالب في فصل */
    List<GradeRecord> findApprovedByStudent(String studentCode, Integer termId) throws SQLException;

    /** @return كل الدرجات المعتمدة في فصل (للتقارير والإحصائيات) */
    List<GradeRecord> findAllApproved(Integer termId) throws SQLException;

    /** يحفظ درجة في فصل: يحدّثها إذا كانت موجودة وإلا يضيفها، ويعيدها لحالة "غير معتمدة". */
    void upsert(Connection conn, int studentPk, int subjectId, int termId, GradeRecord g) throws SQLException;

    /** يعتمد مجموعة درجات. */
    void approve(List<Integer> ids) throws SQLException;

    /** @return عدد الدرجات غير المعتمدة في فصل */
    int countPending(Integer termId) throws SQLException;
}
