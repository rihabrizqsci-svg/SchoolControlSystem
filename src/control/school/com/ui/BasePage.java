package control.school.com.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;

/**
 * صفحة داخل لوحة التحكم. كلاس مجرد (Abstract Class):
 * كل صفحة ترث منه وتبني محتواها، وتعيد تعريف onShow() لتحديث بياناتها (Method Overriding).
 */
public abstract class BasePage extends JPanel {

    protected final JPanel body = new JPanel(new BorderLayout(0, 12));

    protected BasePage(String title, String subtitle) {
        super(new BorderLayout(0, 14));
        setBackground(UITheme.BG);
        setBorder(new EmptyBorder(22, 26, 22, 26));

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 2));
        header.setOpaque(false);
        header.add(UITheme.title(title));
        header.add(UITheme.muted(subtitle));
        add(header, BorderLayout.NORTH);

        body.setOpaque(false);
        add(body, BorderLayout.CENTER);
    }

    // تُستدعى في كل مرة تُفتح فيها الصفحة
    public void onShow() {
    }

    // معالجة موحدة لأخطاء قاعدة البيانات
    protected void dbError(SQLException e) {
        UITheme.error(this, "خطأ في قاعدة البيانات:\n" + e.getMessage());
    }
}
