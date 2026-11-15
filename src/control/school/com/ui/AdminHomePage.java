package control.school.com.ui;

import control.school.com.AppealDAO;
import control.school.com.GradeDAO;
import control.school.com.StudentDAO;
import control.school.com.UserDAO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.sql.SQLException;

// الصفحة الرئيسية للمدير: بطاقات إحصائية
public class AdminHomePage extends BasePage {

    private final JLabel students = statValue();
    private final JLabel users = statValue();
    private final JLabel pending = statValue();
    private final JLabel appeals = statValue();
    private final JLabel status = UITheme.muted(" ");

    public AdminHomePage() {
        super("الرئيسية", "نظرة عامة على حالة النظام");

        JPanel grid = new JPanel(new GridLayout(1, 4, 16, 0));
        grid.setOpaque(false);
        grid.add(statCard("عدد الطلاب", students, UITheme.ACCENT));
        grid.add(statCard("المستخدمون", users, UITheme.PRIMARY));
        grid.add(statCard("درجات بانتظار الاعتماد", pending, UITheme.WARNING));
        grid.add(statCard("تظلمات مفتوحة", appeals, UITheme.DANGER));

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(grid, BorderLayout.NORTH);
        top.add(status, BorderLayout.CENTER);
        body.add(top, BorderLayout.NORTH);
    }

    @Override
    public void onShow() {
        try {
            students.setText(String.valueOf(new StudentDAO().countStudents()));
            users.setText(String.valueOf(new UserDAO().countUsers()));
            pending.setText(String.valueOf(new GradeDAO().countPending()));
            appeals.setText(String.valueOf(new AppealDAO().countOpen()));
            status.setText("متصل بقاعدة البيانات SchoolControlDB");
        } catch (SQLException e) {
            for (JLabel l : new JLabel[]{students, users, pending, appeals}) l.setText("—");
            status.setText(e.getMessage());
        }
    }

    private static JLabel statValue() {
        JLabel l = new JLabel("…");
        l.setFont(UITheme.font(Font.BOLD, 34));
        l.setForeground(UITheme.TEXT);
        return l;
    }

    private static JPanel statCard(String caption, JLabel value, Color color) {
        JPanel card = UITheme.card(new BorderLayout(0, 6));
        card.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 0, 5, color),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(UITheme.BORDER), new EmptyBorder(16, 18, 16, 18))));
        card.add(UITheme.muted(caption), BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }
}
