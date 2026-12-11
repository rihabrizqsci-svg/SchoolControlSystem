package control.school.com.dao;

import control.school.com.model.academic.GradeAppeal;

import java.sql.SQLException;
import java.util.List;

/**
 * واجهة (Interface) الوصول إلى جدول تظلمات الدرجات.
 * <p>طبقة الخدمات تتعامل مع هذه الواجهة فقط، والتنفيذ الفعلي على SQL Server في
 * {@link control.school.com.dao.impl.AppealDAOImpl}.</p>
 */
// OOP: Interface — عقد طبقة الوصول للبيانات (Abstraction): الخدمات لا تعرف تفاصيل SQL
public interface AppealDAO {

    /** يضيف تظلماً جديداً بحالة "قيد المراجعة". */
    void insert(GradeAppeal appeal) throws SQLException;

    /** @return التظلمات ({@code studentCode = null} تعني كل التظلمات) */
    List<GradeAppeal> find(String studentCode) throws SQLException;

    /** يسجل قرار الإدارة في التظلم. */
    void decide(int id, boolean accepted, String decision) throws SQLException;

    /** @return عدد التظلمات قيد المراجعة */
    int countOpen() throws SQLException;
}
