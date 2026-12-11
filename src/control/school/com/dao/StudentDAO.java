package control.school.com.dao;

import control.school.com.model.user.Student;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * واجهة (Interface) الوصول إلى جدول الطلاب وربطهم بأولياء الأمور.
 * <p>طبقة الخدمات تتعامل مع هذه الواجهة فقط، والتنفيذ الفعلي على SQL Server في
 * {@link control.school.com.dao.impl.StudentDAOImpl}.</p>
 */
// OOP: Interface — عقد طبقة الوصول للبيانات (Abstraction): الخدمات لا تعرف تفاصيل SQL
public interface StudentDAO {

    /** يبحث بالرقم أو الاسم أو اسم المستخدم أو الصف. */
    List<Student> search(String keyword) throws SQLException;

    /** @return طلاب صف معين */
    List<Student> findByClass(String className) throws SQLException;

    /** @return أبناء ولي أمر */
    List<Student> findChildrenOf(String guardianUsername) throws SQLException;

    /** @return أسماء الصفوف الموجودة */
    List<String> findClassNames() throws SQLException;

    /** @return عدد الطلاب في كل صف */
    Map<String, Integer> countPerClass() throws SQLException;

    /** إضافة طالب = حساب في Users + سجل في Students (في معاملة واحدة). */
    void insert(Student s) throws SQLException;

    /** يحدّث بيانات الطالب وحسابه، وينشئ له حساباً إذا لم يكن له. */
    void update(Student s) throws SQLException;

    /** يحذف الطالب وكل بياناته المرتبطة وحسابه. */
    void delete(String studentCode) throws SQLException;

    /** @return عدد الطلاب */
    int count() throws SQLException;

    /** يربط الطالب بولي أمر (أو يلغي الربط إذا كان الاسم فارغاً). */
    void linkGuardian(String studentCode, String guardianUsername) throws SQLException;

    /** @return اسم مستخدم ولي الأمر المرتبط، أو نص فارغ */
    String findGuardianOf(String studentCode) throws SQLException;

    /** @return كل روابط أولياء الأمور: رقم القيد ← اسم مستخدم ولي الأمر */
    Map<String, String> findGuardianLinks() throws SQLException;
}
