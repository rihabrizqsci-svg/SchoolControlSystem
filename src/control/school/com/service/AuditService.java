package control.school.com.service;

import control.school.com.dao.AuditDAO;
import control.school.com.dao.DAOFactory;
import control.school.com.model.exception.ServiceException;
import control.school.com.model.exception.ValidationException;
import control.school.com.model.report.AuditEntry;

import java.time.LocalDate;
import java.util.List;

/**
 * سجل العمليات: يحفظ كل عملية مهمة (من أضاف أو عدّل أو حذف، ومتى) ويعرضها للمدير.
 * <p>تسجيل العملية لا يوقف البرنامج أبداً: إذا فشل الحفظ في السجل تستمر العملية الأصلية.</p>
 */
public class AuditService extends BaseService {

    private static final AuditDAO AUDIT_DAO = DAOFactory.getAuditDAO();

    /** يسجل عملية للمستخدم الحالي. */
    public static void log(String action, String details) {
        log(Session.username(), action, details);
    }

    /** يسجل عملية لمستخدم محدد. */
    // OOP: Overloading (Method)
    public static void log(String username, String action, String details) {
        try {
            AUDIT_DAO.insert(username, action, details);
        } catch (Exception e) {
            System.out.println("Audit not saved: " + e.getMessage());
        }
    }

    /** @return سطور السجل حسب البحث والفترة */
    public List<AuditEntry> find(String keyword, LocalDate from, LocalDate to) throws ValidationException, ServiceException {
        if (from.isAfter(to)) throw new ValidationException("تاريخ البداية بعد تاريخ النهاية");
        return execute(() -> AUDIT_DAO.find(keyword, from, to));
    }
}
