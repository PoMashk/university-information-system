package university;

import java.time.LocalDate;

public class DomainChecks {
    private static int checks;
    private static void check(boolean value) { if (!value) throw new AssertionError(); checks++; }
    private static void rejects(Runnable action) {
        try { action.run(); } catch (IllegalArgumentException expected) { checks++; return; }
        throw new AssertionError("Expected rejection");
    }
    public static void main(String[] args) {
        University u = new University("ВГУ");
        Employee dean = new AdministrativeEmployee("A1", "Декан", "dean@example.org");
        u.registerEmployee(dean);
        Faculty f = u.createFaculty("ФКН", dean);
        Institute i = u.createInstitute(f, "Кафедра 1", "Корпус 1");
        Lecturer l = new Lecturer("R1", "Преподаватель", "lecturer@example.org", "Java", i);
        u.registerEmployee(l);
        check(u.getNumberOfEmployees() == 2);
        rejects(() -> u.registerEmployee(new AdministrativeEmployee("A1", "Другой", "x@example.org")));
        rejects(() -> new ResearchEmployee("R2", "Имя", "x@example.org", "Java", null));
        rejects(() -> u.registerEmployee(new ResearchEmployee("R3", "Имя", "x@example.org", "Java", new Institute("Чужая", "Адрес"))));
        Project p = u.createProject("Проект", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31));
        rejects(() -> u.assignToProject(l, p, 0));
        check(p.getParticipations().isEmpty());
        check(u.assignToProject(l, p, 40).getHours() == 40);
        rejects(() -> u.assignToProject(l, p, 20));
        check(p.getParticipations().size() == 1);
        rejects(() -> new Project("Даты", LocalDate.of(2026, 2, 1), LocalDate.of(2026, 1, 1)));
        Course c = u.createCourse("CS1", "Java", 4);
        rejects(() -> u.createCourse("CS1", "Другой", 2));
        rejects(() -> new Course("CS2", "Java", -1));
        u.assignCourse(l, c); u.assignCourse(l, c); check(l.getCourses().size() == 1);
        u.attachResearcher(l, i); check(l.getInstitutes().size() == 1);
        University other = new University("Другой университет");
        rejects(() -> other.registerEmployee(dean));
        check(other.getNumberOfEmployees() == 0 && u.getEmployees().contains(dean));
        Faculty second = u.createFaculty("Другой факультет", dean);
        rejects(() -> second.addInstitute(i));
        check(second.getInstitutes().isEmpty() && f.getInstitutes().contains(i));
        rejects(() -> l.attachToInstitute(new Institute("Чужая", "Адрес")));
        rejects(() -> u.createCourse(" CS1 ", "Другой", 2));
        rejects(() -> u.createFaculty(" ФКН ", dean));
        rejects(() -> u.createProject(" Проект ", p.getStartingDate(), p.getEndDate()));
        rejects(() -> u.appointDean(f, new AdministrativeEmployee("A2", "Чужой", "x@example.org")));
        check(f.getDean() == dean);
        check(u.buildSummary().contains("40 ч"));
        System.out.println("PASS: " + checks + " domain checks");
    }
}
