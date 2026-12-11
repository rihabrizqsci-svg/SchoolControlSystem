package control.school.com.model.academic;

import control.school.com.model.enums.AssessmentComponent;
import control.school.com.model.exception.ValidationException;
import control.school.com.model.interfaces.Validatable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * توزيع درجات المادة في فصل دراسي: قائمة المكونات ودرجة كل مكون، ومجموعها 100.
 * <p>مثال: أعمال السنة 20 + النصفي 30 + النهائي 50، أو: مشاركة 10 + واجبات 10 + نصفي 30 + نهائي 50.</p>
 */
// OOP: Encapsulation + Interface (Validatable)
public class GradeScheme implements Validatable {

    /** مجموع درجات المادة */
    public static final double TOTAL = 100;

    private final int termId;
    private final List<GradeComponent> components;

    public GradeScheme(int termId, List<GradeComponent> components) {
        this.termId = termId;
        this.components = new ArrayList<>(components);
        this.components.sort((a, b) -> Integer.compare(a.getSortOrder(), b.getSortOrder()));
    }

    /**
     * التوزيع الافتراضي (أعمال السنة 20، النصفي 30، النهائي 50) للفصل الذي لم يحدد له المدير توزيعاً.
     *
     * @param termId رقم الفصل
     * @return التوزيع الافتراضي
     */
    public static GradeScheme defaults(int termId) {
        List<GradeComponent> list = new ArrayList<>();
        int order = 1;
        for (AssessmentComponent c : AssessmentComponent.values()) {
            list.add(new GradeComponent(0, termId, c.getArabic(), c.getMaxMark(), c == AssessmentComponent.FINAL, order++));
        }
        return new GradeScheme(termId, list);
    }

    /** يتحقق من التوزيع كاملاً: كل مكون صحيح، الأسماء غير مكررة، المجموع 100، ونهائي واحد على الأكثر. */
    // OOP: Overriding — تنفيذ دالة الواجهة Validatable
    @Override
    public void validate() throws ValidationException {
        if (components.isEmpty()) {
            throw new ValidationException("أضف مكوناً واحداً على الأقل");
        }
        Set<String> names = new HashSet<>();
        int finals = 0;
        for (GradeComponent c : components) {
            c.validate();
            if (!names.add(c.getName())) {
                throw new ValidationException("اسم المكون \"" + c.getName() + "\" مكرر");
            }
            if (c.isFinalExam()) finals++;
        }
        if (finals > 1) {
            throw new ValidationException("حدد مكوناً واحداً فقط كامتحان نهائي");
        }
        if (Math.abs(getTotalMax() - TOTAL) > 0.001) {
            throw new ValidationException("مجموع درجات المكونات يجب أن يساوي " + GradeComponent.format(TOTAL)
                    + "، والمجموع الآن " + GradeComponent.format(getTotalMax()));
        }
    }

    /** @return مجموع الدرجات القصوى لكل المكونات */
    public double getTotalMax() {
        double total = 0;
        for (GradeComponent c : components) total += c.getMaxMark();
        return total;
    }

    /** @return مكون الامتحان النهائي، أو {@code null} إذا لم يُحدد */
    public GradeComponent getFinal() {
        for (GradeComponent c : components) {
            if (c.isFinalExam()) return c;
        }
        return null;
    }

    /**
     * يبحث عن مكون بالاسم المخزن في جدول الدرجات (ويفهم الأسماء القديمة مثل COURSEWORK).
     *
     * @return المكون أو {@code null}
     */
    public GradeComponent find(String storedName) {
        if (storedName == null) return null;
        String name = storedName.trim();
        for (GradeComponent c : components) {
            if (c.getName().equals(name)) return c;
        }
        // بيانات قديمة: COURSEWORK / MIDTERM / FINAL
        AssessmentComponent old = AssessmentComponent.fromDb(name);
        if (old != null) {
            for (GradeComponent c : components) {
                if (c.getName().equals(old.getArabic())) return c;
            }
        }
        return null;
    }

    public int getTermId() {
        return termId;
    }

    /** @return المكونات مرتبة (قائمة للقراءة فقط) */
    public List<GradeComponent> getComponents() {
        return Collections.unmodifiableList(components);
    }

    /** @return عدد المكونات */
    public int size() {
        return components.size();
    }
}
