package control.school.com.model.message;

import control.school.com.model.exception.ValidationException;
import control.school.com.model.interfaces.Validatable;

import java.time.LocalDateTime;

/**
 * رسالة بين معلم وولي أمر داخل التطبيق، وقد تكون رداً على رسالة سابقة.
 */
// OOP: Interface — Message يطبق الواجهة Validatable
public class Message implements Validatable {

    private int id;
    private final String sender;
    private final String receiver;
    private final String studentId;
    private final String title;
    private final String body;
    private final Integer replyTo;    // رقم الرسالة الأصلية إذا كانت هذه رداً
    private LocalDateTime sentAt;
    private boolean read;

    // أسماء للعرض فقط (تُقرأ من قاعدة البيانات)
    private String senderName;
    private String receiverName;
    private String studentName;

    // OOP: Overloading (Constructor) — مُشيد لرسالة جديدة
    public Message(String sender, String receiver, String studentId, String title, String body, Integer replyTo) {
        this.sender = sender;
        this.receiver = receiver;
        this.studentId = studentId;
        this.title = title == null ? "" : title.trim();
        this.body = body == null ? "" : body.trim();
        this.replyTo = replyTo;
    }

    // OOP: Overloading (Constructor) — مُشيد كامل للقراءة من قاعدة البيانات
    public Message(int id, String sender, String receiver, String studentId, String title, String body,
                   Integer replyTo, LocalDateTime sentAt, boolean read) {
        this(sender, receiver, studentId, title, body, replyTo);
        this.id = id;
        this.sentAt = sentAt;
        this.read = read;
    }

    // OOP: Overriding — تنفيذ دالة الواجهة Validatable
    @Override
    public void validate() throws ValidationException {
        if (receiver == null || receiver.isBlank()) {
            throw new ValidationException("الرجاء اختيار المستقبل");
        }
        if (title.isEmpty()) {
            throw new ValidationException("الرجاء كتابة عنوان الرسالة");
        }
        if (body.length() < 2) {
            throw new ValidationException("الرجاء كتابة نص الرسالة");
        }
        if (body.length() > 2000) {
            throw new ValidationException("نص الرسالة طويل جداً (2000 حرف كحد أقصى)");
        }
    }

    /** @return {@code true} إذا كانت هذه الرسالة رداً على رسالة أخرى */
    public boolean isReply() {
        return replyTo != null;
    }

    public int getId() { return id; }
    public String getSender() { return sender; }
    public String getReceiver() { return receiver; }
    public String getStudentId() { return studentId; }
    public String getTitle() { return title; }
    public String getBody() { return body; }
    public Integer getReplyTo() { return replyTo; }
    public LocalDateTime getSentAt() { return sentAt; }
    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }

    public String getSenderName() { return senderName == null ? sender : senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }
    public String getReceiverName() { return receiverName == null ? receiver : receiverName; }
    public void setReceiverName(String receiverName) { this.receiverName = receiverName; }
    public String getStudentName() { return studentName == null ? (studentId == null ? "" : studentId) : studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
}
