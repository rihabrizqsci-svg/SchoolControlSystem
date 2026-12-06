package control.school.com.domain;

/**
 * واجهة (Interface): أي كائن يمكن التحقق من صحة بياناته قبل الحفظ
 */
// OOP: Interface — عقد يطبقه GradeRecord و GradeAppeal
public interface Validatable {
    void validate() throws ValidationException;
}
