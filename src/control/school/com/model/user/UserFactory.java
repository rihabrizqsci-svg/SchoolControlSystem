package control.school.com.model.user;

import control.school.com.model.exception.AuthenticationException;

/**
 * <b>نمط التصميم Factory Method:</b> ينشئ الكائن المناسب من نوع {@link User}
 * حسب دور الحساب، فلا تحتاج بقية الطبقات أن تعرف أي كلاس فرعي ستنشئ.
 */
// Design Pattern: Factory Method + OOP: Polymorphism (يرجع أنواعاً مختلفة كـ User)
public final class UserFactory {

    private UserFactory() {
    }

    /**
     * ينشئ مستخدماً من بيانات حسابه.
     *
     * @param account بيانات الحساب
     * @param profile بيانات الطالب (مطلوبة فقط إذا كان الدور طالباً، وإلا {@code null})
     * @return كائن {@link Administrator} أو {@link Teacher} أو {@link Student} أو {@link Guardian}
     * @throws AuthenticationException إذا كان الدور غير معروف أو حساب الطالب بلا سجل طالب
     */
    public static User create(UserAccount account, StudentProfile profile) throws AuthenticationException {
        if (account.role() == null) {
            throw new AuthenticationException("صلاحية الحساب غير معروفة");
        }
        String fullName = account.fullName() == null ? account.username() : account.fullName();
        switch (account.role()) {
            case ADMINISTRATOR:
                return new Administrator(account.username(), account.password(), 1);
            case TEACHER:
                Teacher t = new Teacher(account.username(), account.password(),
                        account.department() == null ? "" : account.department());
                t.setFullName(fullName);
                return t;
            case GUARDIAN:
                return new Guardian(account.username(), account.password(), fullName);
            case STUDENT:
                if (profile == null) {
                    throw new AuthenticationException("هذا الحساب غير مرتبط بسجل طالب");
                }
                Student s = new Student(account.username(), account.password(), profile.studentCode(),
                        profile.className(), profile.major());
                s.setFullName(profile.fullName());
                return s;
            default:
                throw new AuthenticationException("صلاحية غير مدعومة");
        }
    }
}
