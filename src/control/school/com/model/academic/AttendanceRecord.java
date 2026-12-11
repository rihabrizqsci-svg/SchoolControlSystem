package control.school.com.model.academic;

import control.school.com.model.enums.AttendanceStatus;

import java.time.LocalDate;

/**
 * Record يمثل حضور طالب في يوم معين
 */
public record AttendanceRecord(String studentId, LocalDate date, AttendanceStatus status, String teacher) {
}
