package control.school.com.ui.certificate;

import control.school.com.model.academic.CertificateData;
import control.school.com.ui.common.UITheme;

import javax.swing.*;
import java.awt.*;

/**
 * معاينة الشهادة على الشاشة بنفس شكل الطباعة (تُصغّر لتناسب المساحة المتاحة).
 */
public class CertificatePanel extends JPanel {

    private CertificateData certificate;

    public CertificatePanel() {
        setBackground(new Color(0xE4, 0xE8, 0xEE));
        setPreferredSize(new Dimension(460, 650));
    }

    /** يعرض شهادة ({@code null} = لا شيء). */
    public void setCertificate(CertificateData certificate) {
        this.certificate = certificate;
        repaint();
    }

    public CertificateData getCertificate() {
        return certificate;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        if (certificate == null) {
            g.setColor(UITheme.MUTED);
            g.setFont(UITheme.font(Font.PLAIN, 15));
            String msg = "اختر طالباً لعرض شهادته";
            int w = g.getFontMetrics().stringWidth(msg);
            g.drawString(msg, (getWidth() - w) / 2, getHeight() / 2);
            g.dispose();
            return;
        }
        double pad = 14;
        double scale = Math.min((getWidth() - 2 * pad) / CertificateRenderer.PAGE_W,
                (getHeight() - 2 * pad) / CertificateRenderer.PAGE_H);
        double w = CertificateRenderer.PAGE_W * scale, h = CertificateRenderer.PAGE_H * scale;
        double x = (getWidth() - w) / 2, y = (getHeight() - h) / 2;
        g.setColor(new Color(0, 0, 0, 40));
        g.fillRect((int) x + 4, (int) y + 4, (int) w, (int) h);  // ظل الورقة
        g.translate(x, y);
        g.scale(scale, scale);
        CertificateRenderer.draw(g, certificate);
        g.dispose();
    }
}
