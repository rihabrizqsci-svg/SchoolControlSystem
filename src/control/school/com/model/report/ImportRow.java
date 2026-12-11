package control.school.com.model.report;

import control.school.com.model.user.Student;

/**
 * سطر من ملف استيراد الطلاب بعد فحصه.
 *
 * @param rowNo    رقم السطر في ملف Excel
 * @param student  الطالب
 * @param guardian اسم مستخدم ولي الأمر (أو فارغ)
 * @param status   الحالة
 * @param message  توضيح الحالة
 */
public record ImportRow(int rowNo, Student student, String guardian, Status status, String message) {

    /** حالة السطر */
    public enum Status {
        READY("جاهز للاستيراد"), EXISTS("موجود مسبقاً"), ERROR("خطأ");

        private final String arabic;

        Status(String arabic) {
            this.arabic = arabic;
        }

        @Override
        public String toString() {
            return arabic;
        }
    }
}
