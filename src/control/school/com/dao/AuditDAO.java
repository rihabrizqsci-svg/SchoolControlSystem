package control.school.com.dao;

import control.school.com.model.report.AuditEntry;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * واجهة (Interface) الوصول إلى سجل العمليات {@code AuditLog}.
 * <p>التنفيذ الفعلي على SQL Server في {@link control.school.com.dao.impl.AuditDAOImpl}.</p>
 */
// OOP: Interface — عقد طبقة الوصول للبيانات
public interface AuditDAO {

    /** يضيف سطراً في السجل. */
    void insert(String username, String action, String details) throws SQLException;

    /**
     * @param keyword كلمة بحث في المستخدم أو العملية أو التفاصيل ({@code null} = الكل)
     * @param from    من تاريخ
     * @param to      إلى تاريخ
     * @return السطور (الأحدث أولاً، 1000 سطر كحد أقصى)
     */
    List<AuditEntry> find(String keyword, LocalDate from, LocalDate to) throws SQLException;
}
