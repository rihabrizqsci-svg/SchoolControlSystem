package control.school.com.presentation;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * رسم بياني بسيط بالأعمدة (Bar Chart) مرسوم يدوياً بـ {@link Graphics2D}، بدون مكتبات خارجية.
 * <p>يُستخدم في لوحة التحكم لعرض عدد الطلاب في كل صف.</p>
 */
public class BarChartPanel extends JPanel {

    private Map<String, Integer> data = new LinkedHashMap<>();
    private final Color barColor;

    /**
     * @param barColor لون الأعمدة
     */
    public BarChartPanel(Color barColor) {
        this.barColor = barColor;
        setOpaque(false);
        setPreferredSize(new Dimension(400, 240));
    }

    /**
     * يحدّث بيانات الرسم ويعيد رسمه.
     *
     * @param data التسمية ← القيمة
     */
    public void setData(Map<String, Integer> data) {
        this.data = new LinkedHashMap<>(data);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();
        int top = 24, bottom = 34, side = 16;
        int chartH = h - top - bottom;

        if (data.isEmpty()) {
            g2.setColor(UITheme.MUTED);
            g2.setFont(UITheme.font(Font.PLAIN, 14));
            String msg = "لا توجد بيانات";
            g2.drawString(msg, (w - g2.getFontMetrics().stringWidth(msg)) / 2, h / 2);
            g2.dispose();
            return;
        }

        int max = 1;
        for (int v : data.values()) max = Math.max(max, v);

        // خطوط الشبكة الأفقية
        g2.setColor(UITheme.BORDER);
        for (int i = 0; i <= 4; i++) {
            int y = top + chartH - chartH * i / 4;
            g2.drawLine(side, y, w - side, y);
        }

        int n = data.size();
        int slot = (w - 2 * side) / n;
        int barW = Math.min(56, (int) (slot * 0.55));
        // من اليمين لليسار (اتجاه عربي)
        int i = 0;
        for (Map.Entry<String, Integer> e : data.entrySet()) {
            int cx = w - side - slot * i - slot / 2;
            int barH = (int) Math.round(chartH * (e.getValue() / (double) max));
            int x = cx - barW / 2, y = top + chartH - barH;

            g2.setColor(barColor);
            g2.fillRoundRect(x, y, barW, barH, 8, 8);
            g2.fillRect(x, y + Math.min(8, barH / 2), barW, barH - Math.min(8, barH / 2));

            g2.setColor(UITheme.TEXT);
            g2.setFont(UITheme.font(Font.BOLD, 13));
            String val = String.valueOf(e.getValue());
            g2.drawString(val, cx - g2.getFontMetrics().stringWidth(val) / 2, y - 6);

            g2.setColor(UITheme.MUTED);
            g2.setFont(UITheme.font(Font.PLAIN, 12));
            String label = e.getKey();
            FontMetrics fm = g2.getFontMetrics();
            while (fm.stringWidth(label) > slot - 4 && label.length() > 3) {
                label = label.substring(0, label.length() - 2) + "…";
            }
            g2.drawString(label, cx - fm.stringWidth(label) / 2, h - 12);
            i++;
        }
        g2.dispose();
    }
}
