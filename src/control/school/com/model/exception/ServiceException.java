package control.school.com.model.exception;

/**
 * استثناء مخصص ترميه طبقة الخدمات عند فشل عملية على البيانات
 * (مثل انقطاع الاتصال بقاعدة البيانات)، حتى لا تتعامل الواجهات مع {@code SQLException} مباشرة.
 */
// OOP: Inheritance + Exception Handling — استثناء مخصص
public class ServiceException extends Exception {

    /**
     * @param message رسالة الخطأ للمستخدم
     * @param cause   السبب الأصلي
     */
    public ServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
