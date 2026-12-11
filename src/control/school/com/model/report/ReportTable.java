package control.school.com.model.report;

import java.time.LocalDateTime;
import java.util.List;

/**
 * نتيجة تقرير جاهزة للعرض: عنوان وأعمدة وصفوف وملخص.
 *
 * @param title       عنوان التقرير
 * @param columns     أسماء الأعمدة
 * @param rows        صفوف البيانات
 * @param summary     سطر ملخص يظهر أسفل التقرير
 * @param generatedAt وقت إنشاء التقرير
 */
public record ReportTable(String title, String[] columns, List<Object[]> rows, String summary,
                          LocalDateTime generatedAt) {
}
