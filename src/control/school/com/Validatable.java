package control.school.com;

// واجهة (Interface): أي كائن يمكن التحقق من صحة بياناته قبل الحفظ
public interface Validatable {
    void validate() throws ValidationException;
}
