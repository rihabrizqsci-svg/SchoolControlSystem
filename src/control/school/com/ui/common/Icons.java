package control.school.com.ui.common;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * تحميل الأيقونات والصور من المجلد {@code presentation/icons} داخل المشروع.
 * <p>يمكن تلوين الأيقونة (مثلاً بالأبيض لتظهر على الأزرار والقائمة الجانبية) وتغيير حجمها.
 * إذا لم يُعثر على الصورة يرجع {@code null} ويعمل البرنامج بدونها.</p>
 */
public final class Icons {

    private static final Map<String, ImageIcon> CACHE = new HashMap<>();

    private Icons() {
    }

    /**
     * يرجع الأيقونة بحجمها وألوانها الأصلية.
     *
     * @param name اسم الملف بدون الامتداد (مثل {@code "search"})
     * @param size الحجم بالبكسل
     * @return الأيقونة أو {@code null}
     */
    public static ImageIcon get(String name, int size) {
        return get(name, size, null);
    }

    /**
     * نسخة محمّلة (Overloaded) تلوّن الأيقونة بلون واحد مع الحفاظ على الشفافية.
     *
     * @param name  اسم الملف بدون الامتداد
     * @param size  الحجم بالبكسل
     * @param color اللون (أو {@code null} للألوان الأصلية)
     * @return الأيقونة أو {@code null}
     */
    public static ImageIcon get(String name, int size, Color color) {
        String key = name + "|" + size + "|" + (color == null ? "" : color.getRGB());
        if (CACHE.containsKey(key)) return CACHE.get(key);
        ImageIcon icon = null;
        BufferedImage img = load(name);
        if (img != null) {
            if (color != null) img = tint(img, color);
            icon = new ImageIcon(scale(img, size));
        }
        CACHE.put(key, icon);
        return icon;
    }

    /** @return أيقونة بيضاء (للأزرار الملونة والقائمة الجانبية) */
    public static ImageIcon white(String name, int size) {
        return get(name, size, Color.WHITE);
    }

    /**
     * يرسم الصورة داخل دائرة ملونة (مثلاً شعار المدرسة على دائرة بيضاء فوق خلفية داكنة).
     *
     * @param name     اسم الصورة
     * @param diameter قطر الدائرة
     * @param circle   لون الدائرة
     * @return الأيقونة أو {@code null}
     */
    public static ImageIcon onCircle(String name, int diameter, Color circle) {
        ImageIcon inner = get(name, (int) (diameter * 0.74));
        if (inner == null) return null;
        BufferedImage out = new BufferedImage(diameter, diameter, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(circle);
        g.fillOval(0, 0, diameter, diameter);
        g.drawImage(inner.getImage(), (diameter - inner.getIconWidth()) / 2, (diameter - inner.getIconHeight()) / 2, null);
        g.dispose();
        return new ImageIcon(out);
    }

    /**
     * أيقونة حديثة: رمز أبيض داخل مربع ملون بزوايا دائرية (للقائمة الجانبية وعناوين الصفحات والبطاقات).
     *
     * @param name  اسم الأيقونة
     * @param size  حجم المربع
     * @param color لون الخلفية
     * @return الأيقونة
     */
    public static ImageIcon badge(String name, int size, Color color) {
        String key = "badge|" + name + "|" + size + "|" + color.getRGB();
        if (CACHE.containsKey(key)) return CACHE.get(key);
        BufferedImage out = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setPaint(new GradientPaint(0, 0, color.brighter(), size, size, color));
        int arc = Math.max(6, size / 3);
        g.fillRoundRect(0, 0, size, size, arc, arc);
        ImageIcon inner = white(name, (int) (size * 0.56));
        if (inner != null) {
            g.drawImage(inner.getImage(), (size - inner.getIconWidth()) / 2, (size - inner.getIconHeight()) / 2, null);
        }
        g.dispose();
        ImageIcon icon = new ImageIcon(out);
        CACHE.put(key, icon);
        return icon;
    }

    private static BufferedImage load(String name) {
        try (InputStream in = Icons.class.getResourceAsStream("icons/" + name + ".png")) {
            return in == null ? null : ImageIO.read(in);
        } catch (Exception e) {
            System.out.println("Icon not loaded: " + name);
            return null;
        }
    }

    private static BufferedImage tint(BufferedImage src, Color c) {
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                int alpha = (src.getRGB(x, y) >>> 24);
                out.setRGB(x, y, (alpha << 24) | (c.getRGB() & 0x00FFFFFF));
            }
        }
        return out;
    }

    private static Image scale(BufferedImage src, int size) {
        int w = src.getWidth(), h = src.getHeight();
        double r = Math.min(size / (double) w, size / (double) h);
        int nw = Math.max(1, (int) Math.round(w * r)), nh = Math.max(1, (int) Math.round(h * r));
        BufferedImage out = new BufferedImage(nw, nh, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.drawImage(src, 0, 0, nw, nh, null);
        g.dispose();
        return out;
    }
}
