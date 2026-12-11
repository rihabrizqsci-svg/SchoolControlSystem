package control.school.com.model.exception;

/**
 * استثناء مخصص (Custom Exception) لأخطاء إدخال البيانات
 */
// OOP: Inheritance + Exception Handling — استثناء مخصص
public class ValidationException extends Exception {
    public ValidationException(String message) {
        super(message);
    }
}
