package control.school.com.ui.certificate;

import control.school.com.model.academic.CertificateData;
import control.school.com.model.user.Student;
import control.school.com.ui.common.Icons;
import control.school.com.ui.common.UITheme;

import java.awt.*;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

/**
 * يرسم شهادة الطالب على صفحة A4 باستخدام Graphics2D.
 * <p>نفس الرسم يُستخدم للمعاينة على الشاشة ({@link CertificatePanel}) وللطباعة
 * ({@link CertificatePrinter})، فما تراه هو ما يُطبع.</p>
 */
public final class CertificateRenderer {

    /** عرض صفحة A4 بالنقاط */
    public static final double PAGE_W = 595;
    /** ارتفاع صفحة A4 بالنقاط */
    public static final double PAGE_H = 842;

    private static final Color PRIMARY = new Color(0x1F, 0x4E, 0x79);
    private static final Color ACCENT = new Color(0xC9, 0xA2, 0x27);   // ذهبي
    private static final Color LIGHT = new Color(0xEA, 0xF1, 0xF8);
    private static final Color TEXT = new Color(0x1F, 0x29, 0x33);
    private static final Color MUTED = new Color(0x6B, 0x77, 0x85);
    private static final Color PASS = new Color(0x2E, 0x7D, 0x32);
    private static final Color FAIL = new Color(0xC6, 0x28, 0x28);

    private CertificateRenderer() {
    }

    /**
     * يرسم الشهادة بإحداثيات صفحة A4 (595 × 842).
     *
     * @param g    أداة الرسم (مُحجّمة مسبقاً حسب الشاشة أو الطابعة)
     * @param cert الشهادة
     */
    public static void draw(Graphics2D g, CertificateData cert) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        Student s = cert.getStudent();
        double right = PAGE_W - 48, left = 48, mid = PAGE_W / 2;

        // الخلفية والإطار المزدوج
        g.setColor(Color.WHITE);
        g.fill(new Rectangle.Double(0, 0, PAGE_W, PAGE_H));
        g.setColor(PRIMARY);
        g.setStroke(new BasicStroke(3f));
        g.draw(new Rectangle.Double(20, 20, PAGE_W - 40, PAGE_H - 40));
        g.setColor(ACCENT);
        g.setStroke(new BasicStroke(1f));
        g.draw(new Rectangle.Double(27, 27, PAGE_W - 54, PAGE_H - 54));

        // الرأس: يمين = المدرسة، وسط = الشعار، يسار = العام الدراسي
        Image logo = Icons.get(UITheme.SCHOOL_LOGO, 140) == null ? null : Icons.get(UITheme.SCHOOL_LOGO, 140).getImage();
        if (logo != null) g.drawImage(logo, (int) (mid - 32), 40, 64, 64, null);
        text(g, UITheme.SCHOOL_NAME, right, 60, 13, Font.BOLD, PRIMARY, Align.RIGHT);
        text(g, "نظام الكنترول المدرسي", right, 78, 10.5f, Font.PLAIN, TEXT, Align.RIGHT);
        text(g, "قسم الامتحانات والنتائج", right, 94, 10.5f, Font.PLAIN, MUTED, Align.RIGHT);
        text(g, "العام الدراسي — " + cert.getPeriodName(), left, 60, 10.5f, Font.PLAIN, MUTED, Align.LEFT);
        text(g, cert.getAcademicYear(), left, 78, 13, Font.BOLD, PRIMARY, Align.LEFT);
        text(g, "تاريخ الإصدار: " + cert.getIssueDate(), left, 94, 9.5f, Font.PLAIN, MUTED, Align.LEFT);

        // العنوان
        text(g, "شهادة نتيجة طالب", mid, 134, 24, Font.BOLD, PRIMARY, Align.CENTER);
        g.setColor(ACCENT);
        g.setStroke(new BasicStroke(2f));
        g.draw(new Line2D.Double(mid - 90, 143, mid + 90, 143));
        text(g, cert.getPeriodName() + " — العام الدراسي " + cert.getAcademicYear(), mid, 161, 12, Font.BOLD, ACCENT.darker(), Align.CENTER);
        text(g, "تشهد إدارة المدرسة بأن الطالب المذكور أدناه قد حصل على النتائج التالية",
                mid, 178, 10, Font.PLAIN, MUTED, Align.CENTER);

        // بيانات الطالب
        double boxY = 186, boxH = 78;
        g.setColor(LIGHT);
        g.fill(new RoundRectangle2D.Double(left, boxY, right - left, boxH, 10, 10));
        String rank = cert.getRank() > 0 ? cert.getRank() + " من " + cert.getClassSize() : "—";
        String[][] info = {
                {"اسم الطالب:", s.getFullName(), "رقم القيد:", s.getStudentId()},
                {"الصف:", nz(s.getGradeLevel()), "التخصص:", nz(s.getMajor())},
                {"الترتيب في الصف:", rank, "عدد المواد:", String.valueOf(cert.getSubjectCount())}
        };
        double y = boxY + 22;
        for (String[] line : info) {
            double w1 = text(g, line[0], right - 12, y, 11, Font.PLAIN, MUTED, Align.RIGHT);
            text(g, line[1], right - 18 - w1, y, 11.5f, Font.BOLD, TEXT, Align.RIGHT);
            double w2 = text(g, line[2], mid - 10, y, 11, Font.PLAIN, MUTED, Align.RIGHT);
            text(g, line[3], mid - 16 - w2, y, 11.5f, Font.BOLD, TEXT, Align.RIGHT);
            y += 22;
        }

        // جدول المواد (الأعمدة من اليمين لليسار) — الأعمدة تأتي من الشهادة نفسها (Polymorphism)
        String[] head = cert.getColumns();
        double tableW = 499, firstW = head.length > 7 ? 100 : 125; // عمود المادة أضيق إذا كثرت المكونات
        double[] widths = new double[head.length];
        widths[0] = firstW;
        for (int i = 1; i < head.length; i++) widths[i] = (tableW - firstW) / (head.length - 1);
        int totalCol = cert.getTotalColumn(), statusCol = head.length - 1;
        double tx = right - (right - left - tableW) / 2;   // حافة الجدول اليمنى
        double ty = 284, headH = 34, rowH = 24;
        g.setColor(PRIMARY);
        g.fill(new Rectangle.Double(tx - tableW, ty, tableW, headH));
        double x = tx;
        for (int i = 0; i < head.length; i++) {
            String[] parts = head[i].split("\n");
            double cx = x - widths[i] / 2;
            double fit = widths[i] - 6; // العنوان لا يتجاوز عرض عموده
            if (parts.length == 1) {
                textFit(g, parts[0], cx, ty + 21, 10.5f, Font.BOLD, Color.WHITE, fit);
            } else {
                textFit(g, parts[0], cx, ty + 15, 10, Font.BOLD, Color.WHITE, fit);
                textFit(g, parts[1], cx, ty + 28, 9, Font.PLAIN, Color.WHITE, fit);
            }
            x -= widths[i];
        }
        double ry = ty + headH;
        List<String[]> rows = cert.getRows();
        int row = 0;
        for (String[] cells : rows) {
            if (row % 2 == 1) {
                g.setColor(new Color(0xF7, 0xF9, 0xFC));
                g.fill(new Rectangle.Double(tx - tableW, ry, tableW, rowH));
            }
            String status = cells[statusCol];
            Color statusColor = "ناجح".equals(status) ? PASS : "راسب".equals(status) ? FAIL : MUTED;
            x = tx;
            for (int i = 0; i < cells.length; i++) {
                Color c = i == statusCol ? statusColor : TEXT;
                int style = i == 0 || i == totalCol || i == statusCol ? Font.BOLD : Font.PLAIN;
                text(g, cells[i], x - widths[i] / 2, ry + 16, 10.5f, style, c, Align.CENTER);
                x -= widths[i];
            }
            ry += rowH;
            row++;
        }
        if (rows.isEmpty()) {
            text(g, "لا توجد درجات معتمدة لهذا الطالب بعد", mid, ry + 18, 11, Font.PLAIN, MUTED, Align.CENTER);
            ry += rowH + 4;
        }
        // خطوط الجدول
        g.setColor(new Color(0x9A, 0xA9, 0xB8));
        g.setStroke(new BasicStroke(0.6f));
        g.draw(new Rectangle.Double(tx - tableW, ty, tableW, ry - ty));
        for (double ly = ty + headH; ly < ry; ly += rowH) g.draw(new Line2D.Double(tx - tableW, ly, tx, ly));
        x = tx;
        for (int i = 0; i < widths.length - 1; i++) {
            x -= widths[i];
            g.draw(new Line2D.Double(x, ty, x, ry));
        }

        // الملخص
        double sy = Math.max(ry + 22, 470);
        double cardW = (right - left - 30) / 4;
        String[][] summary = {
                {"المجموع الكلي", fmt(cert.getTotal()) + " / " + cert.getMaxTotal()},
                {"النسبة المئوية", fmt(cert.getPercentage()) + "%"},
                {"التقدير العام", cert.getBand()},
                {"النتيجة النهائية", cert.getResultText()}
        };
        double cx = right;
        for (int i = 0; i < summary.length; i++) {
            boolean last = i == summary.length - 1;
            Color bg = !last ? LIGHT : cert.isPassed() ? new Color(0xE3, 0xF2, 0xE5)
                    : cert.isComplete() ? new Color(0xFB, 0xE4, 0xE4) : LIGHT;
            g.setColor(bg);
            g.fill(new RoundRectangle2D.Double(cx - cardW, sy, cardW, 56, 10, 10));
            text(g, summary[i][0], cx - cardW / 2, sy + 20, 10, Font.PLAIN, MUTED, Align.CENTER);
            Color vc = !last ? PRIMARY : cert.isPassed() ? PASS : cert.isComplete() ? FAIL : MUTED;
            text(g, summary[i][1], cx - cardW / 2, sy + 42, last ? 13.5f : 14, Font.BOLD, vc, Align.CENTER);
            cx -= cardW + 10;
        }
        double ny = sy + 78;
        if (!cert.getFailedSubjects().isEmpty()) {
            text(g, "مواد الرسوب (دور ثانٍ): " + String.join("، ", cert.getFailedSubjects()),
                    right, ny, 10.5f, Font.BOLD, FAIL, Align.RIGHT);
            ny += 20;
        }
        text(g, "التقديرات: ممتاز ≥ 85 · جيد جداً ≥ 75 · جيد ≥ 65 · مقبول ≥ 50 · ضعيف أقل من 50",
                mid, ny, 8.5f, Font.PLAIN, MUTED, Align.CENTER);
        text(g, "شرط النجاح في المادة: المجموع ≥ 50 ودرجة الامتحان النهائي ≥ 40% من درجته",
                mid, ny + 14, 8.5f, Font.PLAIN, MUTED, Align.CENTER);

        // التوقيعات والختم
        double sigY = PAGE_H - 150;
        text(g, "رئيس قسم الكنترول", right - 70, sigY, 11, Font.BOLD, TEXT, Align.CENTER);
        text(g, "مدير المدرسة", left + 70, sigY, 11, Font.BOLD, TEXT, Align.CENTER);
        g.setColor(MUTED);
        g.setStroke(new BasicStroke(0.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{3f, 3f}, 0f));
        g.draw(new Line2D.Double(right - 140, sigY + 32, right, sigY + 32));
        g.draw(new Line2D.Double(left, sigY + 32, left + 140, sigY + 32));
        g.setColor(new Color(0x1F, 0x4E, 0x79, 90));
        g.setStroke(new BasicStroke(1.2f));
        g.drawOval((int) (mid - 38), (int) (sigY - 22), 76, 76);
        text(g, "الختم", mid, sigY + 21, 10, Font.PLAIN, new Color(0x1F, 0x4E, 0x79, 140), Align.CENTER);

        // التذييل
        g.setColor(ACCENT);
        g.setStroke(new BasicStroke(0.8f));
        g.draw(new Line2D.Double(left, PAGE_H - 62, right, PAGE_H - 62));
        text(g, "صدرت هذه الشهادة من نظام الكنترول المدرسي — أي كشط أو تعديل يلغيها", mid, PAGE_H - 46,
                8.5f, Font.PLAIN, MUTED, Align.CENTER);
        text(g, "تصميم وتطوير: م. رحاب النويصري", mid, PAGE_H - 33, 8, Font.PLAIN, MUTED, Align.CENTER);
    }

    private enum Align { LEFT, CENTER, RIGHT }

    // يرسم نصاً ويرجع عرضه (حتى نضع القيمة بجانب العنوان)
    private static double text(Graphics2D g, String s, double x, double y, float size, int style, Color c, Align a) {
        if (s == null) s = "";
        g.setFont(UITheme.font(style, 12).deriveFont(size));
        g.setColor(c);
        double w = g.getFontMetrics().getStringBounds(s, g).getWidth();
        double dx = a == Align.RIGHT ? x - w : a == Align.CENTER ? x - w / 2 : x;
        g.drawString(s, (float) dx, (float) y);
        return w;
    }

    // يكتب النص في المنتصف ويصغّر الخط حتى يتسع في العرض المتاح (أسماء المكونات الطويلة)
    private static void textFit(Graphics2D g, String s, double cx, double y, float size, int style, Color c, double maxWidth) {
        float fitted = size;
        g.setFont(UITheme.font(style, 12).deriveFont(fitted));
        while (fitted > 6.5f && g.getFontMetrics().getStringBounds(s, g).getWidth() > maxWidth) {
            fitted -= 0.5f;
            g.setFont(UITheme.font(style, 12).deriveFont(fitted));
        }
        text(g, s, cx, y, fitted, style, c, Align.CENTER);
    }

    private static String fmt(double v) {
        return v == Math.rint(v) ? String.valueOf((long) v) : String.format(java.util.Locale.ROOT, "%.1f", v);
    }

    private static String nz(String s) {
        return s == null || s.isBlank() ? "—" : s;
    }
}
