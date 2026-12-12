package university;

public class Course {
    private final String id;
    private final String name;
    private final int weeklyDuration;
    public Course(String id, String name, int weeklyDuration) {
        this.id = University.requireText(id); this.name = University.requireText(name);
        if (weeklyDuration <= 0) throw new IllegalArgumentException("Часы должны быть положительными");
        this.weeklyDuration = weeklyDuration;
    }
    public String getId() { return id; }
    public String getName() { return name; }
    public int getWeeklyDuration() { return weeklyDuration; }
    public String toString() { return id + " | " + name + " | " + weeklyDuration + " ч/нед"; }
}
