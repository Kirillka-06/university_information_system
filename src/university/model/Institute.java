package university.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Кафедра. Часть факультета. */
public class Institute {

    private final String name;
    private final String address;
    private final Faculty faculty;
    private final List<ResearchAssociate> members = new ArrayList<>();

    Institute(String name, String address, Faculty faculty) {
        this.name = Checks.text(name, "Название кафедры");
        this.address = Checks.text(address, "Адрес кафедры");
        this.faculty = faculty;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public Faculty getFaculty() {
        return faculty;
    }

    public List<ResearchAssociate> getMembers() {
        return Collections.unmodifiableList(members);
    }

    void addMember(ResearchAssociate associate) {
        members.add(associate);
    }

    void replaceMember(ResearchAssociate predecessor, ResearchAssociate successor) {
        members.set(members.indexOf(predecessor), successor);
    }
}
