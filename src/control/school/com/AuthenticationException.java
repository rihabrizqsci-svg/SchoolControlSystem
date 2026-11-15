package control.school.com;

// استثناء مخصص (Custom Exception) لفشل تسجيل الدخول
public class AuthenticationException extends Exception {
    public AuthenticationException(String message) {
        super(message);
    }
}
