package control.school.com.dao;

import control.school.com.model.academic.GradeComponent;
import control.school.com.model.academic.GradeScheme;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * الوصول لتوزيع الدرجات (مكونات الدرجة لكل فصل) — جدول {@code GradeComponents}.
 */
// OOP: Interface — عقد طبقة الوصول للبيانات
public interface GradeSchemeDAO {

    /** @return مكونات الفصل مرتبة (قائمة فارغة إذا لم يُحدد له توزيع) */
    List<GradeComponent> findByTerm(int termId) throws SQLException;

    /**
     * توزيع درجات الفصل، أو التوزيع الافتراضي إذا لم يحدده المدير.
     * <p>دالة افتراضية (default method) في الواجهة: كل الكلاسات التي تطبق الواجهة تحصل عليها.</p>
     *
     * @param termId الفصل ({@code null} = التوزيع الافتراضي)
     */
    default GradeScheme loadScheme(Integer termId) throws SQLException {
        if (termId == null) return GradeScheme.defaults(0);
        List<GradeComponent> list = findByTerm(termId);
        return list.isEmpty() ? GradeScheme.defaults(termId) : new GradeScheme(termId, list);
    }

    void insert(Connection conn, GradeComponent c) throws SQLException;

    void update(Connection conn, GradeComponent c) throws SQLException;

    void delete(Connection conn, int componentId) throws SQLException;

    /** يحذف توزيع الفصل كاملاً (عند حذف الفصل). */
    void deleteByTerm(int termId) throws SQLException;

    /** @return عدد الدرجات المرصودة لهذا المكون في الفصل */
    int countGrades(int termId, String componentName) throws SQLException;

    /** @return أعلى درجة مرصودة لهذا المكون في الفصل (0 إذا لا توجد) */
    double maxScore(int termId, String componentName) throws SQLException;

    /** يغير اسم المكون في الدرجات المرصودة (عند تعديل اسمه). */
    void renameInGrades(Connection conn, int termId, String oldName, String newName) throws SQLException;
}
