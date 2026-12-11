package control.school.com.service.export;

import java.io.IOException;
import java.nio.file.Path;

/**
 * واجهة (Interface) عامة لتصدير البيانات إلى ملف.
 * <p>يطبقها {@link CertificateExcelExporter} لتصدير الشهادات إلى Excel،
 * ويمكن إضافة تصدير آخر (PDF مثلاً) بكلاس جديد يطبق نفس الواجهة.</p>
 *
 * @param <T> نوع البيانات المصدّرة
 */
// OOP: Interface + Generics — عقد عام للتصدير
public interface Exporter<T> {

    /**
     * يصدّر البيانات إلى ملف.
     *
     * @param data البيانات
     * @param file مسار الملف
     * @throws IOException عند فشل الكتابة
     */
    void export(T data, Path file) throws IOException;

    /** @return امتداد الملف مثل {@code xlsx} */
    String extension();
}
