package university.model;

/** Участие научного сотрудника в проекте (класс ассоциации). */
public class Participation {

    private final int hours;
    private ResearchAssociate associate;
    private final Project project;

    Participation(ResearchAssociate associate, Project project, int hours) {
        this.associate = associate;
        this.project = project;
        this.hours = Checks.positive(hours, "Количество часов");
    }

    public int getHours() {
        return hours;
    }

    public ResearchAssociate getAssociate() {
        return associate;
    }

    public Project getProject() {
        return project;
    }

    void setAssociate(ResearchAssociate successor) {
        this.associate = successor;
    }
}
