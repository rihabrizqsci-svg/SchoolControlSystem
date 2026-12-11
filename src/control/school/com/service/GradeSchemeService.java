package control.school.com.service;

import control.school.com.dao.DAOFactory;
import control.school.com.dao.DbUtil;
import control.school.com.dao.GradeSchemeDAO;
import control.school.com.model.academic.GradeComponent;
import control.school.com.model.academic.GradeScheme;
import control.school.com.model.academic.Term;
import control.school.com.model.exception.ServiceException;
import control.school.com.model.exception.ValidationException;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * خدمة توزيع الدرجات: المدير يحدد مكونات الدرجة ودرجة كل مكون لكل فصل دراسي.
 * <p>مثال: الفصل الأول (أعمال 20، نصفي 30، نهائي 50)، والفصل الثاني (مشاركة 10، واجبات 10، نصفي 30، نهائي 50).</p>
 */
public class GradeSchemeService extends BaseService {

    private final GradeSchemeDAO dao = DAOFactory.getGradeSchemeDAO();

    /**
     * توزيع درجات الفصل. إذا لم يُحدد له توزيع يُحفظ له التوزيع الافتراضي (20 / 30 / 50).
     *
     * @param termId الفصل ({@code null} = الفصل الحالي)
     * @return توزيع الدرجات
     */
    public GradeScheme getScheme(Integer termId) throws ServiceException {
        Integer id = termId;
        if (id == null) {
            Term current = new AcademicService().getCurrentTerm();
            if (current == null) return GradeScheme.defaults(0); // لا يوجد فصل حالي
            id = current.id();
        }
        try {
            List<GradeComponent> list = dao.findByTerm(id);
            if (!list.isEmpty()) return new GradeScheme(id, list);

            // أول مرة: نحفظ التوزيع الافتراضي لهذا الفصل
            GradeScheme defaults = GradeScheme.defaults(id);
            DbUtil.inTransaction(conn -> {
                for (GradeComponent c : defaults.getComponents()) dao.insert(conn, c);
                return null;
            });
            return defaults;
        } catch (SQLException e) {
            throw new ServiceException("تعذرت قراءة توزيع الدرجات:\n" + e.getMessage(), e);
        }
    }

    /**
     * يحفظ توزيع درجات الفصل بعد التحقق منه.
     *
     * @param term       الفصل
     * @param components المكونات بالترتيب المطلوب
     * @throws ValidationException إذا كان المجموع لا يساوي 100، أو حُذف مكون له درجات مرصودة، أو قلّت درجة
     *                             مكون عن درجة مرصودة فيه
     */
    public void save(Term term, List<GradeComponent> components) throws ValidationException, ServiceException {
        if (term == null) throw new ValidationException("اختر الفصل الدراسي أولاً");

        // الترتيب حسب مكان المكون في الجدول
        for (int i = 0; i < components.size(); i++) components.get(i).setSortOrder(i + 1);
        GradeScheme scheme = new GradeScheme(term.id(), components);
        scheme.validate(); // المجموع 100، الأسماء غير مكررة، نهائي واحد

        try {
            Map<Integer, GradeComponent> old = new HashMap<>();
            for (GradeComponent c : getScheme(term.id()).getComponents()) old.put(c.getId(), c);

            // 1) لا يمكن حذف مكون رُصدت له درجات
            List<Integer> kept = new ArrayList<>();
            for (GradeComponent c : components) kept.add(c.getId());
            for (GradeComponent o : old.values()) {
                if (!kept.contains(o.getId())) {
                    int n = dao.countGrades(term.id(), o.getName());
                    if (n > 0) {
                        throw new ValidationException("لا يمكن حذف \"" + o.getName() + "\" لأن له " + n
                                + " درجة مرصودة في " + term.fullName());
                    }
                }
            }
            // 2) لا يمكن تقليل درجة مكون عن أعلى درجة مرصودة فيه
            for (GradeComponent c : components) {
                GradeComponent o = old.get(c.getId());
                if (o == null) continue;
                double highest = dao.maxScore(term.id(), o.getName());
                if (c.getMaxMark() < highest) {
                    throw new ValidationException("لا يمكن جعل درجة \"" + c.getName() + "\" " + c.getMaxMarkText()
                            + " لأن فيه درجة مرصودة " + GradeComponent.format(highest));
                }
            }

            // 3) الحفظ في معاملة واحدة (كلها تنجح أو كلها تُلغى)
            DbUtil.inTransaction(conn -> {
                for (GradeComponent o : old.values()) {
                    if (!kept.contains(o.getId())) dao.delete(conn, o.getId());
                }
                // تغيير الاسم على مرحلتين (اسم مؤقت ثم الاسم الجديد) حتى لا تختلط الدرجات عند تبديل اسمين
                for (GradeComponent c : components) {
                    GradeComponent o = old.get(c.getId());
                    if (o != null && !o.getName().equals(c.getName())) {
                        dao.renameInGrades(conn, term.id(), o.getName(), "~" + c.getId());
                    }
                }
                for (GradeComponent c : components) {
                    GradeComponent o = old.get(c.getId());
                    if (o != null && !o.getName().equals(c.getName())) {
                        dao.renameInGrades(conn, term.id(), "~" + c.getId(), c.getName());
                    }
                }
                for (GradeComponent c : components) {
                    if (old.containsKey(c.getId())) dao.update(conn, c);
                    else dao.insert(conn, c.copyForTerm(term.id()));
                }
                return null;
            });
        } catch (SQLException e) {
            throw new ServiceException("تعذر حفظ توزيع الدرجات:\n" + e.getMessage(), e);
        }
        AuditService.log("تعديل توزيع الدرجات", term.fullName() + " — " + describe(scheme));
    }

    /**
     * ينسخ توزيع درجات فصل إلى فصل جديد (يُستدعى عند إضافة فصل).
     * <p>أي خطأ هنا لا يوقف إضافة الفصل، لأن الفصل يأخذ التوزيع الافتراضي تلقائياً.</p>
     */
    public void copyScheme(Term from, int toTermId) {
        try {
            if (from == null || !dao.findByTerm(toTermId).isEmpty()) return;
            GradeScheme source = getScheme(from.id());
            DbUtil.inTransaction(conn -> {
                for (GradeComponent c : source.getComponents()) dao.insert(conn, c.copyForTerm(toTermId));
                return null;
            });
        } catch (SQLException | ServiceException e) {
            System.out.println("Grade scheme not copied: " + e.getMessage());
        }
    }

    /** @return عدد الدرجات المرصودة لمكون في فصل */
    public int countGrades(Term term, GradeComponent c) throws ServiceException {
        try {
            return dao.countGrades(term.id(), c.getName());
        } catch (SQLException e) {
            throw new ServiceException("تعذرت قراءة الدرجات المرصودة:\n" + e.getMessage(), e);
        }
    }

    /** يحذف توزيع الفصل (عند حذف الفصل). */
    public void deleteScheme(int termId) throws ServiceException {
        try {
            dao.deleteByTerm(termId);
        } catch (SQLException e) {
            throw new ServiceException("تعذر حذف توزيع الدرجات:\n" + e.getMessage(), e);
        }
    }

    /** @return وصف مختصر مثل: أعمال السنة 20 + النصفي 30 + النهائي 50 */
    public static String describe(GradeScheme scheme) {
        StringBuilder sb = new StringBuilder();
        for (GradeComponent c : scheme.getComponents()) {
            if (sb.length() > 0) sb.append(" + ");
            sb.append(c.getName()).append(' ').append(c.getMaxMarkText());
        }
        return sb.toString();
    }
}
