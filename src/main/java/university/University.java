package university;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class University {
    private final String name;
    private final List<Faculty> faculties = new ArrayList<>();
    private final List<Employee> employees = new ArrayList<>();
    private final List<Project> projects = new ArrayList<>();
    private final List<Course> courses = new ArrayList<>();
    public University(String name) { this.name = requireText(name); }
    public static String requireText(String text) {
        if (text == null || text.isBlank()) throw new IllegalArgumentException("Значение не должно быть пустым");
        return text.strip();
    }
    public void registerEmployee(Employee employee) {
        if (employee == null) throw new IllegalArgumentException("Сотрудник обязателен");
        if (employees.stream().anyMatch(e -> e.getSocialSecurityNumber().equals(employee.getSocialSecurityNumber())))
            throw new IllegalArgumentException("Социальный код уже зарегистрирован");
        if (employee instanceof ResearchEmployee researcher)
            for (Institute institute : researcher.getInstitutes()) requireInstitute(institute);
        employee.registerWith(this);
        employees.add(employee);
    }
    public Faculty createFaculty(String name, Employee dean) {
        requireEmployee(dean);
        Faculty faculty = new Faculty(name, dean);
        if (faculties.stream().anyMatch(f -> f.getName().equals(faculty.getName()))) throw new IllegalArgumentException("Факультет уже существует");
        faculties.add(faculty); return faculty;
    }
    public Institute createInstitute(Faculty faculty, String name, String address) {
        if (!faculties.contains(faculty)) throw new IllegalArgumentException("Факультет не найден");
        Institute institute = new Institute(name, address); faculty.addInstitute(institute); return institute;
    }
    public void appointDean(Faculty faculty, Employee dean) {
        if (!faculties.contains(faculty)) throw new IllegalArgumentException("Факультет не найден");
        requireEmployee(dean); faculty.appointDean(dean);
    }
    public void attachResearcher(ResearchEmployee employee, Institute institute) {
        requireEmployee(employee); requireInstitute(institute); employee.attachToInstitute(institute);
    }
    public Project createProject(String name, LocalDate start, LocalDate end) {
        Project project = new Project(name, start, end);
        if (projects.stream().anyMatch(p -> p.getName().equals(project.getName()))) throw new IllegalArgumentException("Проект уже существует");
        projects.add(project); return project;
    }
    public Course createCourse(String id, String name, int hours) {
        Course course = new Course(id, name, hours);
        if (courses.stream().anyMatch(c -> c.getId().equals(course.getId()))) throw new IllegalArgumentException("ID курса уже существует");
        courses.add(course); return course;
    }
    public ProjectParticipation assignToProject(ResearchEmployee employee, Project project, int hours) {
        requireEmployee(employee);
        if (!projects.contains(project)) throw new IllegalArgumentException("Проект не найден");
        return project.addParticipant(employee, hours);
    }
    public void assignCourse(Lecturer lecturer, Course course) {
        requireEmployee(lecturer);
        if (!courses.contains(course)) throw new IllegalArgumentException("Курс не найден");
        lecturer.assignCourse(course);
    }
    private void requireEmployee(Employee employee) {
        if (!employees.contains(employee)) throw new IllegalArgumentException("Сотрудник не зарегистрирован");
    }
    void requireInstitute(Institute institute) {
        if (faculties.stream().noneMatch(f -> f.getInstitutes().contains(institute)))
            throw new IllegalArgumentException("Кафедра не принадлежит университету");
    }
    public String getName() { return name; }
    public int getNumberOfEmployees() { return employees.size(); }
    public List<Faculty> getFaculties() { return List.copyOf(faculties); }
    public List<Employee> getEmployees() { return List.copyOf(employees); }
    public List<Project> getProjects() { return List.copyOf(projects); }
    public List<Course> getCourses() { return List.copyOf(courses); }
    public String buildSummary() {
        StringBuilder out = new StringBuilder("Университет: " + name + "\nСотрудников: " + getNumberOfEmployees() + "\n");
        for (Faculty f : faculties) {
            out.append("Факультет: ").append(f.getName()).append("; декан: ").append(f.getDean().getName()).append('\n');
            for (Institute i : f.getInstitutes()) out.append("  Кафедра: ").append(i).append('\n');
        }
        for (Employee e : employees) {
            out.append(e.getClass().getSimpleName()).append(": ").append(e).append('\n');
            if (e instanceof ResearchEmployee r) out.append("  Область: ").append(r.getResearchArea()).append("; кафедры: ").append(r.getInstitutes()).append('\n');
            if (e instanceof Lecturer l) out.append("  Курсы: ").append(l.getCourses()).append('\n');
        }
        for (Project p : projects) {
            out.append("Проект: ").append(p.getName()).append(" [").append(p.getStartingDate()).append(" — ").append(p.getEndDate()).append("]\n");
            for (ProjectParticipation participation : p.getParticipations()) out.append("  ").append(participation.getEmployee().getName()).append(": ").append(participation.getHours()).append(" ч\n");
        }
        out.append("Каталог курсов: ").append(courses).append('\n');
        return out.toString();
    }
}
