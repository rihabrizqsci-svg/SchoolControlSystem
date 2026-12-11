package control.school.com.model.report;

import java.util.Map;

/**
 * إحصائيات لوحة التحكم الرئيسية.
 *
 * @param students          عدد الطلاب
 * @param teachers          عدد المعلمين
 * @param subjects          عدد المواد
 * @param pendingGrades     درجات بانتظار الاعتماد
 * @param openAppeals       تظلمات قيد المراجعة
 * @param attendanceRate    نسبة الحضور (0 إلى 100) لكل الأيام المسجلة
 * @param passRate          نسبة النجاح (0 إلى 100) من نتائج المواد المكتملة
 * @param studentsPerClass  عدد الطلاب في كل صف
 */
public record DashboardStats(int students, int teachers, int subjects, int pendingGrades, int openAppeals,
                             double attendanceRate, double passRate, Map<String, Integer> studentsPerClass) {
}
