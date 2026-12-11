package control.school.com.ui.common;

import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.GraphicsEnvironment;
import java.io.File;
import java.io.IOException;
import java.util.Locale;

/**
 * اختيار خط المنظومة.
 * <p>الخط المفضل هو <b>خط الجنات (A Jannat LT / Janna LT)</b>، ويُستخدم إذا كان:</p>
 * <ol>
 *   <li>مثبتاً على ويندوز (نقر مزدوج على ملف الخط ← تثبيت)، أو</li>
 *   <li>ملفه (ttf أو otf) موجوداً في مجلد {@code fonts} داخل مجلد المشروع.</li>
 * </ol>
 * <p>إذا لم يوجد، يُستخدم Tahoma لأنه يعرض الحروف العربية متصلة وواضحة.</p>
 */
public final class FontManager {

    /** مجلد ملفات الخطوط الخاصة بالمنظومة (بجانب مجلد src) */
    public static final String FONTS_FOLDER = "fonts";

    /** كلمات يُعرف بها خط الجنات في أسماء الخطوط */
    private static final String[] JANNAT_NAMES = {"jannat", "janna"};

    /** الخطوط البديلة بالترتيب */
    private static final String[] FALLBACK = {"Tahoma", "Segoe UI", "Arial", "DejaVu Sans"};

    /** نص عربي لاختبار الخط (حروف متصلة وهمزات وأرقام) */
    private static final String ARABIC_SAMPLE = "نظام الكنترول المدرسي أإآءؤئى 123";

    private FontManager() {
    }

    /** @return اسم الخط الذي ستستخدمه المنظومة */
    public static String pickFont() {
        loadFontFiles();
        String[] available = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();

        // 1) خط الجنات
        for (String a : available) {
            String low = a.toLowerCase(Locale.ROOT);
            for (String key : JANNAT_NAMES) {
                if (low.contains(key) && !low.contains("bold") && supportsArabic(a)) return a;
            }
        }
        // 2) الخطوط البديلة
        for (String p : FALLBACK) {
            for (String a : available) {
                if (a.equalsIgnoreCase(p) && supportsArabic(a)) return a;
            }
        }
        return Font.DIALOG;
    }

    // يسجّل كل ملفات الخطوط الموجودة في مجلد fonts حتى تستطيع جافا استخدامها
    private static void loadFontFiles() {
        File folder = new File(FONTS_FOLDER);
        File[] files = folder.listFiles((dir, name) -> {
            String n = name.toLowerCase(Locale.ROOT);
            return n.endsWith(".ttf") || n.endsWith(".otf");
        });
        if (files == null) return; // المجلد غير موجود: نكمل بالخطوط المثبتة
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        for (File f : files) {
            try {
                ge.registerFont(Font.createFont(Font.TRUETYPE_FONT, f));
            } catch (FontFormatException | IOException e) {
                // ملف خط تالف أو غير مدعوم: نتجاهله ونكمل بباقي الملفات
                System.out.println("Font not loaded (" + f.getName() + "): " + e.getMessage());
            }
        }
    }

    // الخط مناسب إذا عرض كل الحروف العربية بالعادي والعريض
    private static boolean supportsArabic(String family) {
        return new Font(family, Font.PLAIN, 12).canDisplayUpTo(ARABIC_SAMPLE) == -1
                && new Font(family, Font.BOLD, 12).canDisplayUpTo(ARABIC_SAMPLE) == -1;
    }
}
