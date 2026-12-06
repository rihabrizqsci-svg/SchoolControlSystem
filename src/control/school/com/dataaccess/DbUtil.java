package control.school.com.dataaccess;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * دوال مساعدة مشتركة لطبقة الوصول للبيانات.
 */
public final class DbUtil {

    private DbUtil() {
    }

    /**
     * عمل يُنفذ على قاعدة البيانات داخل معاملة (Transaction).
     *
     * @param <T> نوع النتيجة
     */
    @FunctionalInterface
    public interface SqlWork<T> {
        /**
         * @param conn الاتصال
         * @return نتيجة العمل
         * @throws SQLException عند فشل أي أمر
         */
        T run(Connection conn) throws SQLException;
    }

    /** @return الاتصال المشترك من {@link DatabaseConnection} */
    public static Connection connection() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }

    /**
     * ينفذ مجموعة أوامر كوحدة واحدة: إما تنجح كلها (commit) أو تُلغى كلها (rollback).
     *
     * @param work العمل المطلوب
     * @param <T>  نوع النتيجة
     * @return نتيجة العمل
     * @throws SQLException عند الفشل (بعد التراجع عن التغييرات)
     */
    public static <T> T inTransaction(SqlWork<T> work) throws SQLException {
        Connection conn = connection();
        conn.setAutoCommit(false);
        try {
            T result = work.run(conn);
            conn.commit();
            return result;
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    /**
     * ينفذ استعلاماً يرجع رقماً واحداً (مثل COUNT).
     *
     * @param sql    الاستعلام
     * @param params قيم المعاملات
     * @return الرقم، أو 0 إذا لم توجد نتيجة
     * @throws SQLException عند الفشل
     */
    public static int scalarInt(String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = connection().prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /**
     * ينفذ أمر تعديل (INSERT / UPDATE / DELETE).
     *
     * @param conn   الاتصال
     * @param sql    الأمر
     * @param params قيم المعاملات
     * @return عدد الصفوف المتأثرة
     * @throws SQLException عند الفشل
     */
    public static int update(Connection conn, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            return ps.executeUpdate();
        }
    }

    /**
     * يُدخل صفاً ويرجع رقم المفتاح (id).
     * يعمل سواء كان عمود المفتاح IDENTITY (ترقيم تلقائي) أو لا (نحسب MAX + 1).
     *
     * @param conn     الاتصال
     * @param table    اسم الجدول
     * @param idColumn عمود المفتاح
     * @param columns  الأعمدة
     * @param values   القيم
     * @return رقم المفتاح الجديد
     * @throws SQLException عند الفشل
     */
    public static int insertReturningId(Connection conn, String table, String idColumn,
                                        String[] columns, Object[] values) throws SQLException {
        boolean identity;
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT COLUMNPROPERTY(OBJECT_ID(?), ?, 'IsIdentity')")) {
            ps.setString(1, "dbo." + table);
            ps.setString(2, idColumn);
            try (ResultSet rs = ps.executeQuery()) {
                identity = rs.next() && rs.getInt(1) == 1;
            }
        }

        StringBuilder cols = new StringBuilder();
        StringBuilder marks = new StringBuilder();
        int newId = 0;
        if (!identity) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT ISNULL(MAX(" + idColumn + "), 0) + 1 FROM " + table);
                 ResultSet rs = ps.executeQuery()) {
                rs.next();
                newId = rs.getInt(1);
            }
            cols.append(idColumn).append(", ");
            marks.append("?, ");
        }
        for (int i = 0; i < columns.length; i++) {
            cols.append(columns[i]).append(i < columns.length - 1 ? ", " : "");
            marks.append("?").append(i < columns.length - 1 ? ", " : "");
        }
        String sql = "INSERT INTO " + table + " (" + cols + ") VALUES (" + marks + ")";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            int p = 1;
            if (!identity) ps.setInt(p++, newId);
            for (Object v : values) ps.setObject(p++, v);
            ps.executeUpdate();
            if (identity) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) newId = keys.getInt(1);
                }
            }
        }
        return newId;
    }
}
