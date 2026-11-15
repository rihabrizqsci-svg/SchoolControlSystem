package control.school.com;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    // رابط الاتصال بقاعدة بيانات SQL Server (تأكد من تعديل اسم السيرفر إذا لزم الأمر مثل localhost)
    private static final String URL = "jdbc:sqlserver://localhost\\SQLEXPRESS;databaseName=SchoolControlDB;encrypt=true;trustServerCertificate=true;";
    private static final String USER = "sa"; // اسم المستخدم الخاص بـ SQL Server
    private static final String PASSWORD = "123"; // كلمة المرور الخاصة بك

    // Exception Handling: بدل إرجاع null نرمي SQLException برسالة واضحة
    // حتى تلتقطها الشاشات وتعرضها للمستخدم.
    public static Connection getConnection() throws SQLException {
        try {
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Connected to SQL Server Successfully!");
            return conn;
        } catch (SQLException e) {
            System.out.println("Connection Failed: " + e.getMessage());
            throw new SQLException("تعذر الاتصال بقاعدة البيانات: " + e.getMessage(), e);
        }
    }
}
