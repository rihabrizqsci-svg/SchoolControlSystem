package control.school.com.model.academic;

/**
 * سنة دراسية مثل 2026/2027.
 *
 * @param id      رقم السنة
 * @param name    اسم السنة
 * @param current {@code true} إذا كانت السنة الحالية
 */
public record AcademicYear(int id, String name, boolean current) {

    @Override
    public String toString() {
        return name + (current ? "  (الحالية)" : "");
    }
}
