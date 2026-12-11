package control.school.com.model.exception;

/**
 * استثناء مخصص (Custom Exception) لفشل تسجيل الدخول
 */
// OOP: Inheritance + Exception Handling — استثناء مخصص
public class AuthenticationException extends Exception {
    public AuthenticationException(String message) {
        super(message);
    }
}
