package control.school.com;

// استثناء مخصص (Custom Exception) لأخطاء إدخال البيانات
public class ValidationException extends Exception {
    public ValidationException(String message) {
        super(message);
    }
}
