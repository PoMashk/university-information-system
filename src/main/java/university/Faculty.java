package university;

import java.util.ArrayList;
import java.util.List;

public class Faculty {
    private final String name;
    private Employee dean;
    private final List<Institute> institutes = new ArrayList<>();
    public Faculty(String name, Employee dean) {
        this.name = University.requireText(name); appointDean(dean);
    }
    public void appointDean(Employee dean) {
        if (dean == null) throw new IllegalArgumentException("Декан обязателен");
        this.dean = dean;
    }
    public void addInstitute(Institute institute) {
        if (institute == null) throw new IllegalArgumentException("Кафедра обязательна");
        if (institutes.stream().anyMatch(i -> i.getName().equals(institute.getName())))
            throw new IllegalArgumentException("Кафедра уже существует");
        institute.attachToFaculty(this);
        institutes.add(institute);
    }
    public String getName() { return name; }
    public Employee getDean() { return dean; }
    public List<Institute> getInstitutes() { return List.copyOf(institutes); }
}
