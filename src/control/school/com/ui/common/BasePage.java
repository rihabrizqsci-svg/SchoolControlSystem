package control.school.com.ui.common;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * صفحة داخل لوحة التحكم. كلاس مجرد (Abstract Class):
 * كل صفحة ترث منه وتبني محتواها، وتعيد تعريف onShow() لتحديث بياناتها (Method Overriding).
 */
// OOP: Abstraction + Inheritance — كل صفحات النظام ترث من BasePage
// OOP: Interface — BasePage يطبق الواجهة Refreshable
public abstract class BasePage extends JPanel implements Refreshable {

    protected final JPanel body = new JPanel(new BorderLayout(0, 12));
    private final JLabel headerIcon = new JLabel();

    protected BasePage(String title, String subtitle) {
        super(new BorderLayout(0, 14));
        setBackground(UITheme.BG);
        setBorder(new EmptyBorder(22, 26, 22, 26));

        JPanel texts = new JPanel(new GridLayout(2, 1, 0, 2));
        texts.setOpaque(false);
        texts.add(UITheme.title(title));
        texts.add(UITheme.muted(subtitle));
        JPanel header = new JPanel(new BorderLayout(14, 0));
        header.setOpaque(false);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER), new EmptyBorder(0, 0, 12, 0)));
        header.add(headerIcon, BorderLayout.LINE_START);
        header.add(texts, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        body.setOpaque(false);
        add(body, BorderLayout.CENTER);
    }

    /**
     * يضع أيقونة ملونة بجانب عنوان الصفحة (تستدعيها لوحة التحكم عند إضافة الصفحة).
     *
     * @param iconName اسم الأيقونة
     * @param color    لون الخلفية
     */
    public void setHeaderIcon(String iconName, Color color) {
        headerIcon.setIcon(Icons.badge(iconName, 50, color));
    }

    // تُستدعى في كل مرة تُفتح فيها الصفحة (تنفيذ افتراضي فارغ، والصفحات تعيد تعريفه)
    @Override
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
