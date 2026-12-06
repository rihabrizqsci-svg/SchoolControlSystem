package control.school.com.domain;

import java.time.LocalDate;

/**
 * Record يمثل حضور طالب في يوم معين
 */
public record AttendanceRecord(String studentId, LocalDate date, AttendanceStatus status, String teacher) {
}
