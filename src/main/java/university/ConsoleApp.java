package university;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ConsoleApp {
    private final University university;
    private final Scanner input;
    public ConsoleApp(University university, Scanner input) { this.university = university; this.input = input; }
    public static void main(String[] args) {
        System.setOut(new java.io.PrintStream(System.out, true, java.nio.charset.StandardCharsets.UTF_8));
        ConsoleApp app = new ConsoleApp(new University("ВГУ"), new Scanner(System.in, java.nio.charset.StandardCharsets.UTF_8));
        if (args.length > 0 && args[0].equals("--demo")) { app.loadDemo(); app.showSummary(); }
        else app.run();
    }
    public void run() {
        System.out.println("УНИВЕРСИТЕТСКАЯ ИНФОРМАЦИОННАЯ СИСТЕМА");
        while (true) {
            System.out.println("\n1 Сотрудник  2 Факультет  3 Кафедра  4 Назначить декана\n5 Прикрепить к кафедре  6 Проект  7 Участие в проекте\n8 Курс  9 Назначить курс  10 Сведения  11 Демоданные  0 Выход");
            try {
                String command = read("Команда");
                switch (command) {
                    case "0": return;
                    case "1": registerEmployee(); break;
                    case "2": createFaculty(); break;
                    case "3": createInstitute(); break;
                    case "4": appointDean(); break;
                    case "5": attachResearcher(); break;
                    case "6": createProject(); break;
                    case "7": assignToProject(); break;
                    case "8": createCourse(); break;
                    case "9": assignCourse(); break;
                    case "10": showSummary(); break;
                    case "11": loadDemo(); break;
                    default: System.out.println("Неизвестная команда"); continue;
                }
                System.out.println("Готово");
            } catch (java.util.NoSuchElementException ex) {
                return;
            } catch (IllegalArgumentException | java.time.DateTimeException ex) { System.out.println("Ошибка: " + ex.getMessage()); }
        }
    }
    private String read(String prompt) {
        System.out.print(prompt + ": ");
        return input.nextLine().strip();
    }
    private int number(String prompt) { return Integer.parseInt(read(prompt)); }
    private <T> T choose(List<T> values, String prompt) {
        if (values.isEmpty()) throw new IllegalArgumentException("Список пуст. Сначала добавьте необходимые данные");
        for (int i = 0; i < values.size(); i++) {
            Object value = values.get(i);
            String label = value instanceof Faculty f ? f.getName() : value instanceof Project p ? p.getName() : value.toString();
            System.out.println((i + 1) + ". " + label);
        }
        int index = number(prompt) - 1;
        if (index < 0 || index >= values.size()) throw new IllegalArgumentException("Нет такого номера");
        return values.get(index);
    }
    private List<Institute> institutes() {
        List<Institute> result = new ArrayList<>();
        for (Faculty f : university.getFaculties()) result.addAll(f.getInstitutes());
        return result;
    }
    public void registerEmployee() {
        String type = read("Тип: 1 административный, 2 научный, 3 преподаватель");
        if (!List.of("1", "2", "3").contains(type)) throw new IllegalArgumentException("Неизвестный тип сотрудника");
        String code = read("Социальный код"), name = read("Имя"), email = read("Email");
        Employee employee;
        if (type.equals("1")) employee = new AdministrativeEmployee(code, name, email);
        else {
            String area = read("Область исследований");
            Institute institute = choose(institutes(), "Кафедра");
            employee = type.equals("2") ? new ResearchEmployee(code, name, email, area, institute) : new Lecturer(code, name, email, area, institute);
        }
        university.registerEmployee(employee);
    }
    public void createFaculty() { String name = read("Название факультета"); university.createFaculty(name, choose(university.getEmployees(), "Декан")); }
    public void createInstitute() { Faculty f = choose(university.getFaculties(), "Факультет"); university.createInstitute(f, read("Название кафедры"), read("Адрес")); }
    public void appointDean() { university.appointDean(choose(university.getFaculties(), "Факультет"), choose(university.getEmployees(), "Декан")); }
    public void attachResearcher() {
        ResearchEmployee r = choose(university.getEmployees().stream().filter(ResearchEmployee.class::isInstance).map(ResearchEmployee.class::cast).toList(), "Сотрудник");
        university.attachResearcher(r, choose(institutes(), "Кафедра"));
    }
    public void createProject() { university.createProject(read("Название проекта"), LocalDate.parse(read("Начало ГГГГ-ММ-ДД")), LocalDate.parse(read("Окончание ГГГГ-ММ-ДД"))); }
    public void assignToProject() {
        ResearchEmployee employee = choose(university.getEmployees().stream().filter(ResearchEmployee.class::isInstance).map(ResearchEmployee.class::cast).toList(), "Сотрудник");
        Project project = choose(university.getProjects(), "Проект");
        university.assignToProject(employee, project, number("Часы участия"));
    }
    public void createCourse() { university.createCourse(read("ID курса"), read("Название курса"), number("Часов в неделю")); }
    public void assignCourse() {
        Lecturer lecturer = choose(university.getEmployees().stream().filter(Lecturer.class::isInstance).map(Lecturer.class::cast).toList(), "Преподаватель");
        university.assignCourse(lecturer, choose(university.getCourses(), "Курс"));
    }
    public void showSummary() { System.out.println(university.buildSummary()); }
    public void loadDemo() {
        if (university.getNumberOfEmployees() != 0 || !university.getFaculties().isEmpty()
                || !university.getProjects().isEmpty() || !university.getCourses().isEmpty())
            throw new IllegalArgumentException("Демо загружается только в пустую систему");
        Employee dean = new AdministrativeEmployee("ADM-001", "Иванов Иван", "ivanov@example.org");
        university.registerEmployee(dean);
        Faculty faculty = university.createFaculty("Компьютерных наук", dean);
        Institute institute = university.createInstitute(faculty, "Программирования", "Учебный корпус, кабинет 201");
        Lecturer lecturer = new Lecturer("SCI-001", "Петрова Анна", "petrova@example.org", "Программная инженерия", institute);
        ResearchEmployee researcher = new ResearchEmployee("SCI-002", "Сидоров Павел", "sidorov@example.org", "Анализ данных", institute);
        university.registerEmployee(lecturer); university.registerEmployee(researcher);
        Project project = university.createProject("Аналитика учебных данных", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30));
        university.assignToProject(lecturer, project, 80); university.assignToProject(researcher, project, 120);
        university.assignCourse(lecturer, university.createCourse("CS-101", "Объектно-ориентированное программирование", 4));
    }
}
