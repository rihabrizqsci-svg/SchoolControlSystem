package control.school.com.model.academic;

import control.school.com.model.exception.ValidationException;
import control.school.com.model.interfaces.Validatable;

/**
 * تظلم على درجة (Grade Appeal)
 */
// OOP: Interface — GradeAppeal يطبق الواجهة Validatable
public class GradeAppeal implements Validatable {
    private int id;
    private String studentId;
    private String subject;
    private String reason;
    private String status;   // Pending / Accepted / Rejected
    private String decision;

    // OOP: Overloading (Constructor) — مُشيد كامل للقراءة من قاعدة البيانات
    public GradeAppeal(int id, String studentId, String subject, String reason, String status, String decision) {
        this.id = id;
        this.studentId = studentId;
        this.subject = subject;
        this.reason = reason;
        this.status = status;
        this.decision = decision;
    }

    // OOP: Overloading (Constructor) — مُشيد مختصر لتظلم جديد
    public GradeAppeal(String studentId, String subject, String reason) {
        this(0, studentId, subject, reason, "Pending", null);
    }

    // OOP: Overriding — تنفيذ دالة الواجهة
    @Override
    public void validate() throws ValidationException {
        if (subject == null || subject.isBlank()) {
            throw new ValidationException("الرجاء اختيار المادة");
        }
        if (reason == null || reason.trim().length() < 10) {
            throw new ValidationException("الرجاء كتابة سبب التظلم (10 أحرف على الأقل)");
        }
    }

    public String getStatusArabic() {
        if ("Accepted".equals(status)) return "مقبول";
        if ("Rejected".equals(status)) return "مرفوض";
        return "قيد المراجعة";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getDecision() { return decision; }
    public void setDecision(String decision) { this.decision = decision; }
}
