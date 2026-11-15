package control.school.com;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

// دوال مساعدة لقاعدة البيانات
public final class DbUtil {

    private DbUtil() {
    }

    /**
     * يُدخل صفاً ويرجع رقم المفتاح (id).
     * يعمل سواء كان عمود المفتاح IDENTITY (ترقيم تلقائي) أو لا (نحسب MAX + 1).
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
