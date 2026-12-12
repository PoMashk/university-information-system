package university;

import java.util.ArrayList;
import java.util.List;

public class ResearchEmployee extends Employee {
    private final String researchArea;
    private final List<Institute> institutes = new ArrayList<>();
    public ResearchEmployee(String code, String name, String email, String researchArea, Institute institute) {
        super(code, name, email);
        this.researchArea = University.requireText(researchArea);
        attachToInstitute(institute);
    }
    public void attachToInstitute(Institute institute) {
        if (institute == null) throw new IllegalArgumentException("Кафедра обязательна");
        University owner = getUniversity();
        if (owner != null) owner.requireInstitute(institute);
        if (!institutes.contains(institute)) institutes.add(institute);
    }
    public String getResearchArea() { return researchArea; }
    public List<Institute> getInstitutes() { return List.copyOf(institutes); }
}
