package control.school.com.model.academic;

/**
 * مادة دراسية والمعلم المسندة إليه (كل مادة لها معلم واحد).
 *
 * @param id              رقم المادة
 * @param name            اسم المادة
 * @param teacherUsername اسم مستخدم المعلم، أو {@code null} إذا لم تُسند بعد
 */
public record Subject(int id, String name, String teacherUsername) {

    /** @return {@code true} إذا كانت المادة مسندة لمعلم */
    public boolean isAssigned() {
        return teacherUsername != null && !teacherUsername.isBlank();
    }

    @Override
    public String toString() {
        return name;
    }
}
