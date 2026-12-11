package control.school.com.model.report;

import control.school.com.model.user.Student;

/**
 * سطر في تقرير الغياب: طالب وعدد أيام غيابه وتأخره.
 *
 * @param student  الطالب
 * @param absent   أيام الغياب
 * @param late     أيام التأخير
 * @param days     كل الأيام المسجلة
 * @param guardian اسم مستخدم ولي الأمر (أو فارغ)
 */
public record AbsenceRow(Student student, int absent, int late, int days, String guardian) {

    /** @return نسبة الحضور (حاضر + متأخر) من 0 إلى 100 */
    public double attendanceRate() {
        return days == 0 ? 100 : (days - absent) * 100.0 / days;
    }
}
