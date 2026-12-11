package control.school.com.model.message;

/**
 * جهة يمكن مراسلتها (تظهر في قائمة "إلى" عند كتابة رسالة).
 *
 * @param username    اسم مستخدم المستقبل
 * @param displayName الاسم الذي يظهر في القائمة
 * @param studentId   الطالب المرتبط بالمراسلة (للمعلم)، أو {@code null}
 * @param studentName اسم الطالب، أو {@code null}
 */
public record Contact(String username, String displayName, String studentId, String studentName) {

    @Override
    public String toString() {
        return displayName;
    }
}
