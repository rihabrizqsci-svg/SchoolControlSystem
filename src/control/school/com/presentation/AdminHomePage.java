package control.school.com.presentation;

import control.school.com.application.DashboardService;
import control.school.com.domain.DashboardStats;
import control.school.com.domain.ServiceException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * لوحة التحكم (Dashboard) للمدير: بطاقات إحصائية، ورسم بياني لعدد الطلاب في كل صف،
 * ومؤشرا نسبة الحضور ونسبة النجاح.
 */
public class AdminHomePage extends BasePage {

    private final DashboardService service = new DashboardService();

    private final JLabel students = statValue();
    private final JLabel teachers = statValue();
    private final JLabel subjects = statValue();
    private final JLabel pending = statValue();
    private final JLabel appeals = statValue();
    private final JLabel attendance = statValue();
    private final BarChartPanel chart = new BarChartPanel(UITheme.ACCENT);
    private final JProgressBar attendanceBar = meter(UITheme.SUCCESS);
    private final JProgressBar passBar = meter(UITheme.PRIMARY);
    private final JLabel status = UITheme.muted(" ");

    /** ينشئ لوحة التحكم. */
    public AdminHomePage() {
        super("لوحة التحكم", "نظرة عامة على حالة النظام");

        JPanel grid = new JPanel(new GridLayout(2, 3, 14, 14));
        grid.setOpaque(false);
        grid.add(statCard("عدد الطلاب", students, UITheme.ACCENT));
        grid.add(statCard("عدد المعلمين", teachers, UITheme.PRIMARY));
        grid.add(statCard("عدد المواد", subjects, new Color(0x6A, 0x4C, 0x93)));
        grid.add(statCard("درجات بانتظار الاعتماد", pending, UITheme.WARNING));
        grid.add(statCard("تظلمات قيد المراجعة", appeals, UITheme.DANGER));
        grid.add(statCard("نسبة الحضور", attendance, UITheme.SUCCESS));

        JPanel chartCard = UITheme.card(new BorderLayout(0, 8));
        chartCard.add(UITheme.label("عدد الطلاب في كل صف"), BorderLayout.NORTH);
        chartCard.add(chart, BorderLayout.CENTER);

        JPanel meters = UITheme.card(new GridLayout(4, 1, 0, 8));
        meters.add(UITheme.label("نسبة الحضور العامة"));
        meters.add(attendanceBar);
        meters.add(UITheme.label("نسبة النجاح في المواد"));
        meters.add(passBar);
        JPanel metersWrap = new JPanel(new BorderLayout());
        metersWrap.setOpaque(false);
        metersWrap.add(meters, BorderLayout.NORTH);
        metersWrap.setPreferredSize(new Dimension(280, 0));

        JPanel bottom = new JPanel(new BorderLayout(14, 0));
        bottom.setOpaque(false);
        bottom.add(chartCard, BorderLayout.CENTER);
        bottom.add(metersWrap, BorderLayout.LINE_END);

        JButton refresh = UITheme.button("تحديث", UITheme.PRIMARY, "refresh");
        refresh.addActionListener(e -> onShow());

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(status, BorderLayout.LINE_START);
        footer.add(refresh, BorderLayout.LINE_END);

        body.add(grid, BorderLayout.NORTH);
        body.add(bottom, BorderLayout.CENTER);
        body.add(footer, BorderLayout.SOUTH);
    }

    @Override
    public void onShow() {
        try {
            DashboardStats s = service.getStats();
            showStats(s);
            status.setText("آخر تحديث: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        } catch (ServiceException e) {
            for (JLabel l : new JLabel[]{students, teachers, subjects, pending, appeals, attendance}) l.setText("—");
            status.setText("تعذر تحميل الإحصائيات — تحقق من الاتصال بقاعدة البيانات");
            status.setToolTipText(e.getMessage());
        }
    }

    /**
     * يعرض الإحصائيات في البطاقات والرسم.
     *
     * @param s الإحصائيات
     */
    void showStats(DashboardStats s) {
        students.setText(String.valueOf(s.students()));
        teachers.setText(String.valueOf(s.teachers()));
        subjects.setText(String.valueOf(s.subjects()));
        pending.setText(String.valueOf(s.pendingGrades()));
        appeals.setText(String.valueOf(s.openAppeals()));
        attendance.setText(Math.round(s.attendanceRate()) + "%");
        chart.setData(s.studentsPerClass());
        attendanceBar.setValue((int) Math.round(s.attendanceRate()));
        attendanceBar.setString(Math.round(s.attendanceRate()) + "%");
        passBar.setValue((int) Math.round(s.passRate()));
        passBar.setString(Math.round(s.passRate()) + "%");
    }

    private static JLabel statValue() {
        JLabel l = new JLabel("…");
        l.setFont(UITheme.font(Font.BOLD, 30));
        l.setForeground(UITheme.TEXT);
        return l;
    }

    private static JProgressBar meter(Color color) {
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setUI(new javax.swing.plaf.basic.BasicProgressBarUI());
        bar.setStringPainted(true);
        bar.setForeground(color);
        bar.setBackground(UITheme.BG);
        bar.setBorderPainted(false);
        bar.setFont(UITheme.font(Font.BOLD, 13));
        bar.setPreferredSize(new Dimension(200, 26));
        return bar;
    }

    private static JPanel statCard(String caption, JLabel value, Color color) {
        JPanel card = UITheme.card(new BorderLayout(0, 4));
        card.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 0, 5, color),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(UITheme.BORDER), new EmptyBorder(12, 16, 12, 16))));
        card.add(UITheme.muted(caption), BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }
}
