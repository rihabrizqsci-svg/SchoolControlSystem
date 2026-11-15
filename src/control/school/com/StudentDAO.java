package control.school.com;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class StudentDAO {

    // دالة لإضافة طالب جديد إلى قاعدة البيانات
    public boolean addStudent(Student student) {
        String query = "INSERT INTO Students (username, password, studentId, gradeLevel, major) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, student.getUsername());
            pstmt.setString(2, student.getPassword());
            pstmt.setString(3, student.getStudentId());
            pstmt.setString(4, student.getGradeLevel());
            pstmt.setString(5, student.getMajor());
            
            int rowsInserted = pstmt.executeUpdate();
            if (rowsInserted > 0) {
                System.out.println("A new student was inserted successfully!");
                return true;
            }
        } catch (SQLException e) {
            System.out.println("Error while inserting student: " + e.getMessage());
        }
        return false;
    }
}