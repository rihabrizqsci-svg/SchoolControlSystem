package control.school.com.service.report;

import control.school.com.model.report.ReportTable;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * خدمة التقارير: توفر قائمة التقارير المتاحة وتصدير أي تقرير إلى ملف CSV يفتح في Excel.
 */
public class ReportService {

    /** @return كل التقارير المتاحة في النظام */
    public List<Report> getAvailableReports() {
        return List.of(
                new StudentsByClassReport(),
                new StudentResultsReport(),
                new AttendanceSummaryReport(),
                new SubjectPerformanceReport()
        );
    }

    /**
     * يصدّر التقرير إلى ملف CSV بترميز UTF-8 (مع BOM حتى يظهر العربي صحيحاً في Excel).
     *
     * @param table التقرير
     * @param file  مسار الملف
     * @throws IOException عند فشل الكتابة
     */
    public void exportCsv(ReportTable table, Path file) throws IOException {
        try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(file, StandardCharsets.UTF_8))) {
            out.print('﻿');
            out.println(csv(table.title()));
            out.println(csv("تاريخ الإنشاء: " + table.generatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))));
            out.println();
            out.println(join(table.columns()));
            for (Object[] row : table.rows()) out.println(join(row));
            out.println();
            out.println(csv(table.summary()));
        }
    }

    private static String join(Object[] values) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(csv(String.valueOf(values[i])));
        }
        return sb.toString();
    }

    private static String csv(String v) {
        return "\"" + v.replace("\"", "\"\"") + "\"";
    }
}
