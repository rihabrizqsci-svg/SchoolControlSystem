/**
 * <b>الطبقة 2 — طبقة التطبيق / الخدمات (Application Layer):</b> تنفذ حالات الاستخدام
 * (تسجيل الدخول، إدخال الدرجات، الاعتماد، التقارير، لوحة التحكم...).
 * <p>تنسق بين طبقة المجال ({@code domain}) وطبقة الوصول للبيانات ({@code dataaccess})،
 * وتحول أخطاء قاعدة البيانات إلى {@link control.school.com.domain.ServiceException}.</p>
 */
package control.school.com.application;
