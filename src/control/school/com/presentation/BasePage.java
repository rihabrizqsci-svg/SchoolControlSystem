package control.school.com.presentation;

import control.school.com.application.*;
import control.school.com.domain.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * صفحة داخل لوحة التحكم. كلاس مجرد (Abstract Class):
 * كل صفحة ترث منه وتبني محتواها، وتعيد تعريف onShow() لتحديث بياناتها (Method Overriding).
 */
// OOP: Abstraction + Inheritance — كل صفحات النظام ترث من BasePage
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

    /**
     * يعرض رسالة الخطأ للمستخدم (أخطاء الخدمات أو التحقق من البيانات).
     *
     * @param e الاستثناء
     */
    protected void showError(Exception e) {
        UITheme.error(this, e); // يستدعي النسخة المحمّلة (Overloading)
    }
}
