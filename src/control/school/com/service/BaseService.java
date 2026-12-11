package control.school.com.service;

import control.school.com.model.exception.ServiceException;

import java.sql.SQLException;

/**
 * الكلاس الأب المجرد لكل خدمات طبقة التطبيق.
 * <p>يوفر طريقة موحدة لتحويل أخطاء قاعدة البيانات ({@link SQLException})
 * إلى {@link ServiceException} برسالة مفهومة، فلا تتعامل طبقة الواجهات مع JDBC.</p>
 */
// OOP: Abstraction — كلاس مجرد ترث منه كل الخدمات
public abstract class BaseService {

    /**
     * عملية على قاعدة البيانات قد ترمي {@link SQLException}.
     *
     * @param <T> نوع النتيجة
     */
    @FunctionalInterface
    protected interface DataCall<T> {
        T call() throws SQLException;
    }

    /**
     * ينفذ العملية ويحول أي خطأ في قاعدة البيانات إلى {@link ServiceException}.
     *
     * @param action العملية
     * @param <T>    نوع النتيجة
     * @return نتيجة العملية
     * @throws ServiceException عند فشل قاعدة البيانات
     */
    protected <T> T execute(DataCall<T> action) throws ServiceException {
        try {
            return action.call();
        } catch (SQLException e) {
            throw new ServiceException("خطأ في قاعدة البيانات:\n" + e.getMessage(), e);
        }
    }
}
