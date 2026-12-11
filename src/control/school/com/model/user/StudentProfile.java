package control.school.com.model.user;

/**
 * البيانات الأكاديمية للطالب كما هي في جدول {@code Students}.
 *
 * @param studentCode رقم القيد
 * @param fullName    الاسم الكامل
 * @param className   الصف الدراسي
 * @param major       التخصص
 */
public record StudentProfile(String studentCode, String fullName, String className, String major) {
}
