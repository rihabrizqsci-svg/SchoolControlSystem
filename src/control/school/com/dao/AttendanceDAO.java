package control.school.com.dao;

import control.school.com.model.academic.AttendanceRecord;
import control.school.com.model.enums.AttendanceStatus;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * واجهة (Interface) الوصول إلى جدول الحضور.
 * <p>طبقة الخدمات تتعامل مع هذه الواجهة فقط، والتنفيذ الفعلي على SQL Server في
 * {@link control.school.com.dao.impl.AttendanceDAOImpl}.</p>
 */
// OOP: Interface — عقد طبقة الوصول للبيانات (Abstraction): الخدمات لا تعرف تفاصيل SQL
public interface AttendanceDAO {

    /** @return حضور يوم معين: رقم القيد ← الحالة */
    Map<String, AttendanceStatus> findByDate(LocalDate date) throws SQLException;

    /** يحفظ حضور مجموعة طلاب في فصل (يستبدل أي تسجيل سابق لنفس اليوم) في معاملة واحدة. */
    void saveAll(List<AttendanceRecord> records, int termId) throws SQLException;

    /** @return سجل حضور طالب في فصل (الأحدث أولاً)، و {@code termId = null} لكل الفصول */
    List<AttendanceRecord> findByStudent(String studentCode, Integer termId) throws SQLException;

    /** @return كل سجلات الحضور في فصل (للتقارير والإحصائيات) */
    List<AttendanceRecord> findAll(Integer termId) throws SQLException;
}
