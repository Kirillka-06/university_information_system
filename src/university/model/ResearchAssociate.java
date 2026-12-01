package university.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Научный сотрудник. Прикреплён минимум к одной кафедре. */
public class ResearchAssociate extends Employee {

    private final String fieldOfStudy;
    private final List<Institute> institutes = new ArrayList<>();
    private final List<Participation> participations = new ArrayList<>();

    ResearchAssociate(int ssNo, String name, String email, String fieldOfStudy) {
        super(ssNo, name, email);
        this.fieldOfStudy = fieldOfStudy;
    }

    public String getFieldOfStudy() {
        return fieldOfStudy;
    }

    public List<Institute> getInstitutes() {
        return Collections.unmodifiableList(institutes);
    }

    public List<Participation> getParticipations() {
        return Collections.unmodifiableList(participations);
    }

    public int getTotalProjectHours() {
        int total = 0;
        for (Participation participation : participations) {
            total += participation.getHours();
        }
        return total;
    }

    @Override
    public String getPosition() {
        return "Научный сотрудник";
    }

    @Override
    public String describe() {
        StringBuilder text = new StringBuilder(super.describe());
        text.append("\n  Область исследований: ").append(fieldOfStudy);
        for (Institute institute : institutes) {
            text.append("\n  Кафедра: ").append(institute.getName());
        }
        for (Participation participation : participations) {
            text.append("\n  Проект: ").append(participation.getProject().getName())
                .append(", часов: ").append(participation.getHours());
        }
        return text.toString();
    }

    void attachTo(Institute institute) {
        if (institutes.contains(institute)) {
            throw new DomainException("Сотрудник уже прикреплён к кафедре " + institute.getName());
        }
        institutes.add(institute);
        institute.addMember(this);
    }

    void addParticipation(Participation participation) {
        participations.add(participation);
    }

    /** Передаёт все связи объекту «преподаватель», который заменяет этот объект. */
    void handOverTo(Lecturer successor) {
        for (Institute institute : institutes) {
            institute.replaceMember(this, successor);
            successor.addInstitute(institute);
        }
        for (Participation participation : participations) {
            participation.setAssociate(successor);
            successor.addParticipation(participation);
        }
        Faculty faculty = getLedFaculty();
        if (faculty != null) {
            faculty.replaceDean(this, successor);
        }
        institutes.clear();
        participations.clear();
    }

    void addInstitute(Institute institute) {
        institutes.add(institute);
    }
}
