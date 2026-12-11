package control.school.com.model.interfaces;

import control.school.com.model.enums.Role;
import control.school.com.model.user.Guardian;
import control.school.com.model.user.Teacher;

/**
 * واجهة (Interface) لكل مستخدم يستطيع إرسال واستقبال الرسائل داخل التطبيق.
 * <p>يطبقها {@code Teacher} (يراسل أولياء الأمور) و {@code Guardian} (يراسل المعلمين).
 * الطالب والمدير لا يطبقانها، لذلك لا تظهر لهما صفحة الرسائل.</p>
 */
// OOP: Interface — يطبقها Teacher و Guardian، ونستخدمها مع instanceof لإظهار صفحة الرسائل
public interface Communicable {

    /**
     * @return الدور الذي يمكن لهذا المستخدم مراسلته
     */
    Role getMessageRecipientRole();

    /**
     * دالة افتراضية (default method) داخل الواجهة.
     *
     * @param role دور المستقبل
     * @return {@code true} إذا كان مسموحاً بمراسلة هذا الدور
     */
    default boolean canMessage(Role role) {
        return role == getMessageRecipientRole();
    }
}
