package control.school.com.model.report;

import java.time.LocalDateTime;

/**
 * سطر في سجل العمليات: من فعل ماذا ومتى.
 *
 * @param id       رقم السطر
 * @param at       وقت العملية
 * @param username المستخدم
 * @param action   نوع العملية (مثل: إضافة طالب)
 * @param details  التفاصيل
 */
public record AuditEntry(int id, LocalDateTime at, String username, String action, String details) {
}
