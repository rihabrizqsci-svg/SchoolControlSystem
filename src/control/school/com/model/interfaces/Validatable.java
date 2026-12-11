package control.school.com.model.interfaces;

import control.school.com.model.academic.GradeAppeal;
import control.school.com.model.academic.GradeRecord;
import control.school.com.model.exception.ValidationException;
import control.school.com.model.message.Message;

/**
 * واجهة (Interface): أي كائن يمكن التحقق من صحة بياناته قبل الحفظ.
 * <p>يطبقها: {@code GradeRecord} و {@code GradeAppeal} و {@code Message}.</p>
 */
// OOP: Interface — عقد يطبقه GradeRecord و GradeAppeal و Message
public interface Validatable {

    /**
     * يتحقق من صحة البيانات.
     *
     * @throws ValidationException إذا كانت البيانات ناقصة أو غير صحيحة
     */
    void validate() throws ValidationException;
}
