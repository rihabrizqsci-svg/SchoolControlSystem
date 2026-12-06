package control.school.com.domain;

/**
 * Record (كائن غير قابل للتعديل) يمثل درجة طالب في مكون من مكونات مادة،
 * ويطبق الواجهة {@link Validatable} للتحقق من الدرجة قبل الحفظ.
 */
public record GradeRecord(int id, String studentId, String subject,
                          AssessmentComponent component, double mark,
                          String teacher, boolean approved) implements Validatable {

    // OOP: Overriding — تنفيذ دالة الواجهة Validatable
    @Override
    public void validate() throws ValidationException {
        if (studentId == null || studentId.isBlank()) {
            throw new ValidationException("رقم القيد مطلوب");
        }
        if (subject == null || subject.isBlank()) {
            throw new ValidationException("الرجاء اختيار المادة");
        }
        if (mark < 0 || mark > component.getMaxMark()) {
            throw new ValidationException("درجة الطالب " + studentId + " يجب أن تكون بين 0 و "
                    + component.getMaxMark() + " في " + component.getArabic());
        }
    }
}
