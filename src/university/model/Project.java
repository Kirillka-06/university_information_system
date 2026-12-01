package university.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Научный проект с заранее известными датами начала и окончания. */
public class Project {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final String name;
    private final LocalDate start;
    private final LocalDate end;
    private final List<Participation> participations = new ArrayList<>();

    Project(String name, LocalDate start, LocalDate end) {
        this.name = Checks.text(name, "Название проекта");
        if (end.isBefore(start)) {
            throw new DomainException("Дата окончания проекта раньше даты начала");
        }
        this.start = start;
        this.end = end;
    }

    public String getName() {
        return name;
    }

    public LocalDate getStart() {
        return start;
    }

    public LocalDate getEnd() {
        return end;
    }

    public List<Participation> getParticipations() {
        return Collections.unmodifiableList(participations);
    }

    public int getTotalHours() {
        int total = 0;
        for (Participation participation : participations) {
            total += participation.getHours();
        }
        return total;
    }

    public boolean hasParticipant(ResearchAssociate associate) {
        for (Participation participation : participations) {
            if (participation.getAssociate() == associate) {
                return true;
            }
        }
        return false;
    }

    public String describe() {
        return name + " (" + start.format(FORMAT) + " - " + end.format(FORMAT)
                + "), участников: " + participations.size() + ", часов: " + getTotalHours();
    }

    void addParticipation(Participation participation) {
        participations.add(participation);
    }
}
