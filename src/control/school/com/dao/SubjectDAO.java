package control.school.com.dao;

import control.school.com.model.academic.Subject;

import java.sql.SQLException;
import java.util.List;

/**
 * واجهة (Interface) الوصول إلى جدول المواد {@code Subjects} وإسنادها للمعلمين.
 * <p>التنفيذ الفعلي على SQL Server في {@link control.school.com.dao.impl.SubjectDAOImpl}.</p>
 */
// OOP: Interface — عقد طبقة الوصول للبيانات
public interface SubjectDAO {

    /** @return كل المواد مع معلم كل مادة */
    List<Subject> findAll() throws SQLException;

    /** @return أسماء كل المواد */
    List<String> findSubjectNames() throws SQLException;

    /** @return أسماء المواد المسندة لمعلم */
    List<String> findSubjectsOfTeacher(String teacherUsername) throws SQLException;

    /** @return رقم المادة، أو {@code null} إذا لم توجد */
    Integer findSubjectId(String subjectName) throws SQLException;

    /** @return المادة بالاسم، أو {@code null} */
    Subject findByName(String subjectName) throws SQLException;

    /** يضيف مادة جديدة (بدون معلم) ويرجع رقمها. */
    int insert(String subjectName) throws SQLException;

    /** يسند المادة لمعلم ({@code null} = إلغاء الإسناد). */
    void assignTeacher(int subjectId, String teacherUsername) throws SQLException;

    /** يلغي إسناد كل مواد المعلم (عند حذفه). */
    void unassignAll(String teacherUsername) throws SQLException;

    /** @return عدد المواد */
    int count() throws SQLException;
}
