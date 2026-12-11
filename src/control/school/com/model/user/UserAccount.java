package control.school.com.model.user;

import control.school.com.model.enums.Role;

/**
 * بيانات حساب مستخدم كما هي في جدول {@code Users}.
 *
 * @param userId     رقم المستخدم
 * @param username   اسم المستخدم
 * @param password   كلمة المرور
 * @param role       الدور
 * @param fullName   الاسم الكامل
 * @param department القسم (للمعلم)
 */
public record UserAccount(int userId, String username, String password, Role role,
                          String fullName, String department) {
}
