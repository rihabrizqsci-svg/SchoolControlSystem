package control.school.com.service.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * تشفير كلمات المرور قبل حفظها في قاعدة البيانات.
 * <p>لا تُحفظ كلمة المرور نفسها أبداً، بل بصمتها (Hash) بخوارزمية SHA-256 مع "ملح" (Salt)
 * عشوائي مختلف لكل مستخدم، وتكرار 10000 مرة، فلا يمكن معرفة كلمة المرور حتى لو سُرقت قاعدة البيانات.</p>
 * <p>الصيغة المخزنة: {@code sha256$<salt بصيغة Base64>$<البصمة بصيغة hex>}</p>
 */
public final class PasswordHasher {

    private static final String PREFIX = "sha256$";
    private static final int ITERATIONS = 10_000;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordHasher() {
    }

    /**
     * @param password كلمة المرور
     * @return القيمة المشفرة التي تُحفظ في قاعدة البيانات
     */
    public static String hash(String password) {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        return PREFIX + Base64.getEncoder().encodeToString(salt) + "$" + digest(salt, password);
    }

    /**
     * يتحقق من كلمة المرور. يقبل أيضاً كلمات المرور القديمة غير المشفرة (حتى يتم تحويلها).
     *
     * @param password كلمة المرور المدخلة
     * @param stored   القيمة المخزنة في قاعدة البيانات
     * @return {@code true} إذا كانت صحيحة
     */
    public static boolean matches(String password, String stored) {
        if (password == null || stored == null) return false;
        if (!isHashed(stored)) return stored.equals(password); // كلمة مرور قديمة غير مشفرة
        String[] parts = stored.split("\\$");
        if (parts.length != 3) return false;
        byte[] salt = Base64.getDecoder().decode(parts[1]);
        return MessageDigest.isEqual(digest(salt, password).getBytes(StandardCharsets.US_ASCII),
                parts[2].getBytes(StandardCharsets.US_ASCII));
    }

    /** @return {@code true} إذا كانت القيمة مشفرة مسبقاً */
    public static boolean isHashed(String stored) {
        return stored != null && stored.startsWith(PREFIX);
    }

    private static String digest(byte[] salt, String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            byte[] h = md.digest(password.getBytes(StandardCharsets.UTF_8));
            for (int i = 1; i < ITERATIONS; i++) {
                md.reset();
                h = md.digest(h);
            }
            StringBuilder sb = new StringBuilder();
            for (byte b : h) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 غير متوفر", e);
        }
    }
}
