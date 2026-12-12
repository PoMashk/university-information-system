package university;

public class ProjectParticipation {
    private final ResearchEmployee employee;
    private final Project project;
    private final int hours;
    public ProjectParticipation(ResearchEmployee employee, Project project, int hours) {
        if (employee == null || project == null || hours <= 0)
            throw new IllegalArgumentException("Нужны сотрудник, проект и положительные часы");
        this.employee = employee; this.project = project; this.hours = hours;
    }
    public ResearchEmployee getEmployee() { return employee; }
    public Project getProject() { return project; }
    public int getHours() { return hours; }
}
