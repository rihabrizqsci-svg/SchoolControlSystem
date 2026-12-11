package control.school.com.ui.common;

/**
 * واجهة (Interface) لأي عنصر في الواجهة يعيد تحميل بياناته عند ظهوره.
 * <p>تطبقها {@link BasePage}، فتستدعي {@link BaseDashboard} الدالة {@link #onShow()}
 * عند فتح أي صفحة دون أن تعرف نوعها (Polymorphism).</p>
 */
// OOP: Interface — تطبقها BasePage وكل الصفحات التي ترث منها
public interface Refreshable {

    /** تُستدعى في كل مرة يظهر فيها العنصر للمستخدم. */
    void onShow();
}
