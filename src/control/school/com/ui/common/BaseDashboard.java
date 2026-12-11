package control.school.com.ui.common;

import control.school.com.model.academic.Term;
import control.school.com.model.exception.ServiceException;
import control.school.com.model.user.Guardian;
import control.school.com.model.user.Student;
import control.school.com.model.user.Teacher;
import control.school.com.model.user.User;
import control.school.com.service.AcademicService;
import control.school.com.service.Session;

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
// OOP: Abstraction + Inheritance — كل لوحات التحكم ترث من BaseDashboard
public abstract class BaseDashboard extends JFrame {

    protected final User user;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final JPanel menu = new JPanel();
    private final List<JButton> navButtons = new ArrayList<>();
    private final List<BasePage> pages = new ArrayList<>();
    private final List<String> menuTitles = new ArrayList<>();
    private final JLabel lblTerm = new JLabel();
    private final JLabel lblClock = new JLabel();
    private static final java.time.format.DateTimeFormatter CLOCK =
            java.time.format.DateTimeFormatter.ofPattern("EEEE  yyyy-MM-dd  HH:mm", java.util.Locale.forLanguageTag("ar"));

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

    /**
     * نسخة محمّلة (Overloaded) تضيف أيقونة للعنصر في القائمة الجانبية.
     *
     * @param menuTitle عنوان العنصر
     * @param iconName  اسم الأيقونة
     * @param page      الصفحة
     */
    // OOP: Overloading (Method) — addPage بدون أيقونة، و addPage مع أيقونة
    protected void addPage(String menuTitle, String iconName, BasePage page) {
        addPage(menuTitle, page);
        Color color = UITheme.PALETTE[(navButtons.size() - 1) % UITheme.PALETTE.length];
        JButton b = navButtons.get(navButtons.size() - 1);
        b.setIcon(Icons.badge(iconName, 30, color));
        b.setIconTextGap(12);
        page.setHeaderIcon(iconName, color);
    }

    protected void addPage(String menuTitle, BasePage page) {
        int index = pages.size();
        pages.add(page);
        menuTitles.add(menuTitle);
        content.add(page, String.valueOf(index));

        JButton b = new JButton(menuTitle);
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        b.setFont(UITheme.font(Font.PLAIN, 15));
        b.setForeground(Color.WHITE);
        b.setBackground(UITheme.PRIMARY_DARK);
        b.setHorizontalAlignment(SwingConstants.RIGHT);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(8, 16, 8, 16));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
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

    /**
     * يضيف عداداً بجانب عنوان الصفحة في القائمة الجانبية (مثل عدد الرسائل الجديدة).
     *
     * @param page  الصفحة
     * @param count العدد (0 = إخفاء العداد)
     */
    public void setBadge(BasePage page, int count) {
        int i = pages.indexOf(page);
        if (i < 0) return;
        navButtons.get(i).setText(menuTitles.get(i) + (count > 0 ? "  (" + count + ")" : ""));
    }

    /**
     * يحدد الاسم الذي يظهر في الشريط العلوي (Polymorphism: كل نوع مستخدم له اسم كامل).
     */
    private String displayName() {
        if (user instanceof Teacher t) return t.getFullName();
        if (user instanceof Guardian g && g.getFullName() != null) return g.getFullName();
        if (user instanceof Student s) return s.getFullName();
        return user.getUsername();
    }

    /** يحدّث الفصل الدراسي الحالي الظاهر في الشريط العلوي. */
    public void refreshTermLabel() {
        try {
            Term t = new AcademicService().getCurrentTerm();
            lblTerm.setText(t == null ? "لا يوجد فصل حالي" : t.fullName());
            lblTerm.setBackground(t == null ? UITheme.DANGER : UITheme.SIDEBAR_HOVER);
        } catch (ServiceException e) {
            lblTerm.setText("—");
        }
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

        JLabel appName = new JLabel(UITheme.APP_NAME, Icons.onCircle(UITheme.SCHOOL_LOGO, 38, Color.WHITE), SwingConstants.LEADING);
        appName.setIconTextGap(10);
        appName.setFont(UITheme.font(Font.BOLD, 20));
        appName.setForeground(Color.WHITE);
        header.add(appName, BorderLayout.LINE_START);

        lblTerm.setFont(UITheme.font(Font.BOLD, 13));
        lblTerm.setForeground(Color.WHITE);
        lblTerm.setOpaque(true);
        lblTerm.setBackground(UITheme.SIDEBAR_HOVER);
        lblTerm.setBorder(new EmptyBorder(5, 12, 5, 12));
        lblTerm.setIcon(Icons.white("calendar", 16));
        lblTerm.setIconTextGap(8);
        refreshTermLabel();

        // الساعة والتاريخ (تتحدث كل 20 ثانية)
        lblClock.setFont(UITheme.font(Font.PLAIN, 13));
        lblClock.setForeground(new Color(0xDC, 0xE8, 0xF4));
        lblClock.setIcon(Icons.white("clock", 15));
        lblClock.setIconTextGap(6);
        Runnable tick = () -> lblClock.setText(java.time.LocalDateTime.now().format(CLOCK));
        tick.run();
        new javax.swing.Timer(20_000, e -> tick.run()).start();

        JLabel who = new JLabel("مرحباً، " + displayName() + "  |  " + roleTitle);
        who.setFont(UITheme.font(Font.PLAIN, 14));
        who.setForeground(new Color(0xDC, 0xE8, 0xF4));

        JButton about = UITheme.button("حول البرنامج", UITheme.ACCENT, "info");
        about.setBorder(new EmptyBorder(6, 14, 6, 14));
        about.addActionListener(e -> new AboutDialog(this).setVisible(true));

        JButton password = UITheme.button("تغيير كلمة المرور", UITheme.SIDEBAR_HOVER, "key");
        password.setBorder(new EmptyBorder(6, 14, 6, 14));
        password.addActionListener(e -> new ChangePasswordDialog(this, user).setVisible(true));

        JButton logout = UITheme.button("تسجيل خروج", UITheme.DANGER, "logout");
        logout.setBorder(new EmptyBorder(6, 14, 6, 14));
        logout.addActionListener(e -> {
            if (UITheme.confirm(this, "هل تريد تسجيل الخروج؟")) {
                Session.end();
                dispose();
                new LoginFrame().setVisible(true);
            }
        });

        JPanel right = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        right.setOpaque(false);
        right.add(lblTerm);
        right.add(who);
        right.add(password);
        right.add(about);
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

        JPanel footer = new JPanel(new GridLayout(4, 1, 0, 4));
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(10, 0, 14, 0));
        lblClock.setHorizontalAlignment(SwingConstants.CENTER);
        footer.add(lblClock);
        footer.add(UITheme.credit(new Color(0xC9, 0xDB, 0xEC)));
        footer.add(UITheme.supervisor(new Color(0xC9, 0xDB, 0xEC)));
        JLabel uni = new JLabel(UITheme.SCHOOL_NAME + " · 2026", SwingConstants.CENTER);
        uni.setFont(UITheme.font(Font.PLAIN, 11));
        uni.setForeground(new Color(0x8F, 0xA8, 0xC2));
        footer.add(uni);
        side.add(footer, BorderLayout.SOUTH);
        return side;
    }
}
