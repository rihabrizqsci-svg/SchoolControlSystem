package control.school.com.presentation;

import control.school.com.application.*;
import control.school.com.domain.*;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * نافذة إضافة طالب (من Sprint 2)، تحفظ عبر {@code StudentService}.
 */
public class StudentFrame extends JFrame {
    private JTextField txtUsername, txtStudentId, txtGradeLevel, txtMajor;
    private JPasswordField txtPassword;
    private JButton btnSave;

    public StudentFrame() {
        setTitle("إضافة طالب جديد - School Control System");
        setSize(420, 340);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        // حقل اسم المستخدم
        JLabel lblUsername = new JLabel("اسم المستخدم:");
        lblUsername.setBounds(30, 30, 100, 25);
        add(lblUsername);

        txtUsername = new JTextField();
        txtUsername.setBounds(150, 30, 200, 25);
        add(txtUsername);

        // حقل كلمة المرور
        JLabel lblPassword = new JLabel("كلمة المرور:");
        lblPassword.setBounds(30, 70, 100, 25);
        add(lblPassword);

        txtPassword = new JPasswordField();
        txtPassword.setBounds(150, 70, 200, 25);
        add(txtPassword);

        // حقل رقم القيد
        JLabel lblStudentId = new JLabel("رقم القيد:");
        lblStudentId.setBounds(30, 110, 100, 25);
        add(lblStudentId);

        txtStudentId = new JTextField();
        txtStudentId.setBounds(150, 110, 200, 25);
        add(txtStudentId);

        // حقل الصف الدراسي
        JLabel lblGradeLevel = new JLabel("الصف الدراسي:");
        lblGradeLevel.setBounds(30, 150, 100, 25);
        add(lblGradeLevel);

        txtGradeLevel = new JTextField();
        txtGradeLevel.setBounds(150, 150, 200, 25);
        add(txtGradeLevel);

        // حقل التخصص
        JLabel lblMajor = new JLabel("التخصص:");
        lblMajor.setBounds(30, 190, 100, 25);
        add(lblMajor);

        txtMajor = new JTextField();
        txtMajor.setBounds(150, 190, 200, 25);
        add(txtMajor);

        // زر الحفظ
        btnSave = new JButton("حفظ الطالب");
        btnSave.setBounds(150, 235, 200, 35);
        add(btnSave);

        // الحدث عند الضغط على زر الحفظ
        btnSave.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = txtUsername.getText();
                String password = new String(txtPassword.getPassword());
                String studentId = txtStudentId.getText();
                String gradeLevel = txtGradeLevel.getText();
                String major = txtMajor.getText();

                if (username.isEmpty() || password.isEmpty() || studentId.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "الرجاء تعبئة الحقول الإجبارية!", "خطأ", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // إنشاء كائن الطالب واستدعاء طبقة الخدمات لحفظه في قاعدة البيانات
                Student student = new Student(username, password, studentId, gradeLevel, major);
                try {
                    new StudentService().save(student, true, "");
                    JOptionPane.showMessageDialog(null, "تم حفظ الطالب بنجاح في قاعدة البيانات!");
                    dispose(); // إغلاق النافذة بعد الحفظ
                } catch (ValidationException | ServiceException ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage(), "خطأ", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new StudentFrame().setVisible(true);
            }
        });
    }
}