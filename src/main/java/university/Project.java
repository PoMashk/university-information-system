package university;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Project {
    private final String name;
    private final LocalDate startingDate;
    private final LocalDate endDate;
    private final List<ProjectParticipation> participations = new ArrayList<>();
    public Project(String name, LocalDate startingDate, LocalDate endDate) {
        this.name = University.requireText(name);
        if (startingDate == null || endDate == null || endDate.isBefore(startingDate))
            throw new IllegalArgumentException("Некорректные даты проекта");
        this.startingDate = startingDate; this.endDate = endDate;
    }
    public ProjectParticipation addParticipant(ResearchEmployee employee, int hours) {
        if (participations.stream().anyMatch(p -> p.getEmployee() == employee))
            throw new IllegalArgumentException("Сотрудник уже участвует в проекте");
        ProjectParticipation participation = new ProjectParticipation(employee, this, hours);
        participations.add(participation);
        return participation;
    }
    public String getName() { return name; }
    public LocalDate getStartingDate() { return startingDate; }
    public LocalDate getEndDate() { return endDate; }
    public List<ProjectParticipation> getParticipations() { return List.copyOf(participations); }
}
