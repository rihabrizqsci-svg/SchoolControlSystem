package control.school.com.dataaccess;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * <b>نمط التصميم Singleton:</b> يوجد كائن واحد فقط من هذا الكلاس في البرنامج كله،
 * ويحتفظ باتصال واحد مشترك مع قاعدة بيانات SQL Server.
 * <p>
 * المُشيد {@code private} فلا يمكن إنشاء كائن من خارج الكلاس، والوصول يكون عبر {@link #getInstance()}.
 * إذا انقطع الاتصال يُعاد فتحه تلقائياً عند الطلب التالي.
 * </p>
 */
// Design Pattern: Singleton
public final class DatabaseConnection {

    // رابط الاتصال بقاعدة بيانات SQL Server (SQLEXPRESS على المنفذ الثابت 1433)
    private static final String URL = "jdbc:sqlserver://localhost:1433;databaseName=SchoolControlDB;encrypt=true;trustServerCertificate=true;";
    private static final String USER = "sa"; // اسم المستخدم الخاص بـ SQL Server
    private static final String PASSWORD = "123"; // كلمة المرور الخاصة بك

    /** الكائن الوحيد (volatile لضمان الأمان مع تعدد الخيوط) */
    private static volatile DatabaseConnection instance;

    /** الاتصال المشترك */
    private Connection connection;

    /** مُشيد خاص يمنع الإنشاء من خارج الكلاس. */
    private DatabaseConnection() {
    }

    /**
     * يرجع الكائن الوحيد، وينشئه عند أول استدعاء فقط (Lazy Initialization).
     *
     * @return الكائن الوحيد من {@code DatabaseConnection}
     */
    public static DatabaseConnection getInstance() {
        if (instance == null) {
            synchronized (DatabaseConnection.class) {
                if (instance == null) {
                    instance = new DatabaseConnection();
                }
            }
        }
        return instance;
    }

    /**
     * يرجع الاتصال المشترك، ويفتحه إذا لم يكن مفتوحاً.
     * <p>لا تُغلق هذا الاتصال في طبقة الوصول للبيانات؛ استخدم {@link #close()} عند إنهاء البرنامج.</p>
     *
     * @return اتصال مفتوح بقاعدة البيانات
     * @throws SQLException إذا تعذر الاتصال
     */
    public synchronized Connection getConnection() throws SQLException {
        try {
            if (connection == null || connection.isClosed() || !connection.isValid(2)) {
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("Connected to SQL Server Successfully!");
            }
            return connection;
        } catch (SQLException e) {
            System.out.println("Connection Failed: " + e.getMessage());
            throw new SQLException("تعذر الاتصال بقاعدة البيانات: " + e.getMessage(), e);
        }
    }

    /** يغلق الاتصال المشترك (يُستدعى عند الخروج من البرنامج). */
    public synchronized void close() {
        try {
            if (connection != null && !connection.isClosed()) connection.close();
        } catch (SQLException e) {
            System.out.println("Error while closing connection: " + e.getMessage());
        }
    }
}
