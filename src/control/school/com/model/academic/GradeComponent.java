package control.school.com.model.academic;

import control.school.com.model.exception.ValidationException;
import control.school.com.model.interfaces.Validatable;

import java.util.Objects;

/**
 * مكوّن من مكونات درجة المادة في فصل دراسي، مثل: أعمال السنة (20) أو الامتحان النهائي (50).
 * <p>المدير هو من يحدد المكونات ودرجاتها لكل فصل (الفصل الأول له توزيع، والثاني له توزيع).</p>
 */
// OOP: Encapsulation — الحقول private مع getters/setters
// OOP: Interface — يطبق Validatable للتحقق قبل الحفظ
public class GradeComponent implements Validatable {

    /** أقصى طول لاسم المكون (حجم عمود assessment_name في جدول Grades) */
    public static final int MAX_NAME_LENGTH = 30;

    private int id;             // 0 = مكون جديد لم يُحفظ بعد
    private int termId;
    private String name;
    private double maxMark;
    private boolean finalExam;  // الامتحان النهائي: تُطبق عليه قاعدة 40%
    private int sortOrder;

    public GradeComponent(int id, int termId, String name, double maxMark, boolean finalExam, int sortOrder) {
        this.id = id;
        this.termId = termId;
        this.name = name == null ? "" : name.trim();
        this.maxMark = maxMark;
        this.finalExam = finalExam;
        this.sortOrder = sortOrder;
    }

    /** @return نسخة من المكون لفصل آخر (بدون رقم، لتُحفظ كمكون جديد) */
    public GradeComponent copyForTerm(int otherTermId) {
        return new GradeComponent(0, otherTermId, name, maxMark, finalExam, sortOrder);
    }

    // OOP: Overriding — تنفيذ دالة الواجهة Validatable
    @Override
    public void validate() throws ValidationException {
        if (name.isEmpty()) {
            throw new ValidationException("اكتب اسم المكون (مثل: أعمال السنة)");
        }
        if (name.length() > MAX_NAME_LENGTH) {
            throw new ValidationException("اسم المكون \"" + name + "\" طويل، الحد الأقصى " + MAX_NAME_LENGTH + " حرفاً");
        }
        if (maxMark <= 0 || maxMark > 100) {
            throw new ValidationException("درجة \"" + name + "\" يجب أن تكون أكبر من 0 ولا تزيد عن 100");
        }
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getTermId() { return termId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name == null ? "" : name.trim(); }
    public double getMaxMark() { return maxMark; }
    public void setMaxMark(double maxMark) { this.maxMark = maxMark; }
    public boolean isFinalExam() { return finalExam; }
    public void setFinalExam(boolean finalExam) { this.finalExam = finalExam; }
    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }

    /** @return الدرجة بدون ".0" (20 بدل 20.0) */
    public String getMaxMarkText() {
        return format(maxMark);
    }

    /** @return الرقم بدون ".0" إذا كان صحيحاً */
    public static String format(double value) {
        return value == Math.rint(value) ? String.valueOf((long) value) : String.valueOf(value);
    }

    // مكونان متساويان إذا كانا لنفس الفصل وبنفس الاسم
    // OOP: Overriding — equals و hashCode من الكلاس Object
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof GradeComponent other)) return false;
        return termId == other.termId && name.equals(other.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(termId, name);
    }

    @Override
    public String toString() {
        return name + " (" + getMaxMarkText() + ")";
    }
}
