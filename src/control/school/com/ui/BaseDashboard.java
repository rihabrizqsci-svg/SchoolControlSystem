package control.school.com.ui;

import control.school.com.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * الإطار العام لكل لوحات التحكم: شريط علوي + قائمة جانبية + منطقة محتوى.
 * كلاس مجرد: كل دور (مدير/معلم/طالب/ولي أمر) يعيد تعريف buildPages() بصفحاته الخاصة.
 */
public abstract class BaseDashboard extends JFrame {

    protected final User user;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final JPanel menu = new JPanel();
    private final List<JButton> navButtons = new ArrayList<>();
    private final List<BasePage> pages = new ArrayList<>();

    protected BaseDashboard(User user, String roleTitle) {
        super("School Control System - " + roleTitle);
        this.user = user;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1150, 720);
        setMinimumSize(new Dimension(950, 600));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.add(buildHeader(roleTitle), BorderLayout.NORTH);
        root.add(buildSidebar(), BorderLayout.LINE_START);
        content.setBackground(UITheme.BG);
        root.add(content, BorderLayout.CENTER);
        setContentPane(root);

        buildPages();
        UITheme.rtl(root);
        if (!pages.isEmpty()) showPage(0);
    }

    // كل لوحة تحكم تضيف صفحاتها هنا
    protected abstract void buildPages();

    protected void addPage(String menuTitle, BasePage page) {
        int index = pages.size();
        pages.add(page);
        content.add(page, String.valueOf(index));

        JButton b = new JButton(menuTitle);
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        b.setFont(UITheme.font(Font.PLAIN, 15));
        b.setForeground(Color.WHITE);
        b.setBackground(UITheme.PRIMARY_DARK);
        b.setHorizontalAlignment(SwingConstants.RIGHT);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(12, 20, 12, 20));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        b.setAlignmentX(Component.RIGHT_ALIGNMENT);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> showPage(index));
        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (b.getClientProperty("active") == null) b.setBackground(UITheme.SIDEBAR_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (b.getClientProperty("active") == null) b.setBackground(UITheme.PRIMARY_DARK);
            }
        });
        navButtons.add(b);
        menu.add(b);
    }

    private void showPage(int index) {
        cards.show(content, String.valueOf(index));
        for (int i = 0; i < navButtons.size(); i++) {
            JButton b = navButtons.get(i);
            boolean active = i == index;
            b.putClientProperty("active", active ? Boolean.TRUE : null);
            b.setBackground(active ? UITheme.ACCENT : UITheme.PRIMARY_DARK);
            b.setFont(UITheme.font(active ? Font.BOLD : Font.PLAIN, 15));
        }
        pages.get(index).onShow();
    }

    private JPanel buildHeader(String roleTitle) {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PRIMARY);
        header.setBorder(new EmptyBorder(12, 20, 12, 20));

        JLabel appName = new JLabel("نظام الكنترول المدرسي");
        appName.setFont(UITheme.font(Font.BOLD, 20));
        appName.setForeground(Color.WHITE);
        header.add(appName, BorderLayout.LINE_START);

        JLabel who = new JLabel("مرحباً، " + user.getUsername() + "  |  " + roleTitle);
        who.setFont(UITheme.font(Font.PLAIN, 14));
        who.setForeground(new Color(0xDC, 0xE8, 0xF4));

        JButton logout = UITheme.button("تسجيل خروج", UITheme.DANGER);
        logout.setBorder(new EmptyBorder(6, 14, 6, 14));
        logout.addActionListener(e -> {
            if (UITheme.confirm(this, "هل تريد تسجيل الخروج؟")) {
                dispose();
                new LoginFrame().setVisible(true);
            }
        });

        JPanel right = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        right.setOpaque(false);
        right.add(who);
        right.add(logout);
        header.add(right, BorderLayout.LINE_END);
        return header;
    }

    private JPanel buildSidebar() {
        JPanel side = new JPanel(new BorderLayout());
        side.setBackground(UITheme.PRIMARY_DARK);
        side.setPreferredSize(new Dimension(240, 0));
        side.setBorder(new MatteBorder(0, 0, 0, 1, UITheme.PRIMARY_DARK));

        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setOpaque(false);
        menu.setBorder(new EmptyBorder(16, 0, 0, 0));
        side.add(menu, BorderLayout.NORTH);

        JLabel footer = new JLabel("Omar Al-Mukhtar University", SwingConstants.CENTER);
        footer.setFont(UITheme.font(Font.PLAIN, 11));
        footer.setForeground(new Color(0x8F, 0xA8, 0xC2));
        footer.setBorder(new EmptyBorder(10, 0, 12, 0));
        side.add(footer, BorderLayout.SOUTH);
        return side;
    }
}
