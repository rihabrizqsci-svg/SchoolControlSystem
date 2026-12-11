package control.school.com.ui.common;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * نافذة "حول البرنامج": شعار المدرسة واسم النظام والإصدار وبيانات المطوّرة.
 */
public class AboutDialog extends JDialog {

    /**
     * @param owner النافذة الأم
     */
    public AboutDialog(Window owner) {
        super(owner, "حول البرنامج", ModalityType.APPLICATION_MODAL);

        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBackground(Color.WHITE);
        root.setBorder(new EmptyBorder(24, 40, 20, 40));

        JLabel logo = new JLabel(Icons.get(UITheme.SCHOOL_LOGO, 110));
        root.add(center(logo));
        root.add(Box.createVerticalStrut(10));
        root.add(center(text(UITheme.APP_NAME, Font.BOLD, 20, UITheme.PRIMARY)));
        root.add(center(text("School Control System — " + UITheme.APP_VERSION, Font.PLAIN, 13, UITheme.MUTED)));
        root.add(Box.createVerticalStrut(14));
        root.add(center(text(UITheme.SCHOOL_NAME, Font.PLAIN, 14, UITheme.TEXT)));
        root.add(center(text("مقرر البرمجة كائنية التوجه المتقدمة PGCS653", Font.PLAIN, 13, UITheme.TEXT)));
        root.add(Box.createVerticalStrut(16));

        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(320, 2));
        root.add(sep);
        root.add(Box.createVerticalStrut(12));
        root.add(center(text(UITheme.DEVELOPER, Font.BOLD, 16, UITheme.ACCENT)));
        root.add(center(text(UITheme.SUPERVISOR, Font.BOLD, 15, UITheme.PRIMARY)));
        root.add(center(text("Java Swing · SQL Server · 2026", Font.PLAIN, 12, UITheme.MUTED)));
        root.add(center(text("الأيقونات: Font Awesome Free (CC BY 4.0)", Font.PLAIN, 11, UITheme.MUTED)));
        root.add(Box.createVerticalStrut(16));

        JButton ok = UITheme.button("إغلاق", UITheme.PRIMARY);
        ok.addActionListener(e -> dispose());
        root.add(center(ok));

        setContentPane(root);
        UITheme.rtl(root);
        getRootPane().setDefaultButton(ok);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private static JLabel text(String s, int style, int size, Color color) {
        JLabel l = new JLabel(s, SwingConstants.CENTER);
        l.setFont(UITheme.font(style, size));
        l.setForeground(color);
        return l;
    }

    private static JComponent center(JComponent c) {
        c.setAlignmentX(Component.CENTER_ALIGNMENT);
        return c;
    }
}
