package university;

import java.util.ArrayList;
import java.util.List;

public class Lecturer extends ResearchEmployee {
    private final List<Course> courses = new ArrayList<>();
    public Lecturer(String code, String name, String email, String area, Institute institute) {
        super(code, name, email, area, institute);
    }
    public void assignCourse(Course course) {
        if (course == null) throw new IllegalArgumentException("Курс обязателен");
        if (!courses.contains(course)) courses.add(course);
    }
    public List<Course> getCourses() { return List.copyOf(courses); }
}
