package control.school.com.service.report;

import control.school.com.model.exception.ServiceException;
import control.school.com.model.report.ReportTable;

/**
 * <b>نمط التصميم Strategy:</b> كل تقرير هو "استراتيجية" مستقلة لإنتاج جدول بيانات.
 * <p>شاشة التقارير تتعامل مع أي تقرير عبر هذه الواجهة فقط، فإضافة تقرير جديد
 * لا تتطلب تعديل الشاشة؛ يكفي إنشاء كلاس جديد يطبق {@code Report}.</p>
 */
// Design Pattern: Strategy + OOP: Interface
public interface Report {

    /** @return عنوان التقرير */
    String getTitle();

    /** @return وصف مختصر لمحتوى التقرير */
    String getDescription();

    /**
     * ينتج التقرير من بيانات قاعدة البيانات الحالية.
     *
     * @return جدول التقرير
     * @throws ServiceException عند فشل قاعدة البيانات
     */
    ReportTable generate() throws ServiceException;
}
