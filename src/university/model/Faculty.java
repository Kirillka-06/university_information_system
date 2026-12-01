package university.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Факультет. Состоит из кафедр и возглавляется деканом. */
public class Faculty {

    private final String name;
    private Employee dean;
    private final List<Institute> institutes = new ArrayList<>();

    Faculty(String name) {
        this.name = Checks.text(name, "Название факультета");
    }

    public String getName() {
        return name;
    }

    public Employee getDean() {
        return dean;
    }

    public List<Institute> getInstitutes() {
        return Collections.unmodifiableList(institutes);
    }

    Institute addInstitute(String instituteName, String address) {
        Institute institute = new Institute(instituteName, address, this);
        institutes.add(institute);
        return institute;
    }

    void assignDean(Employee newDean) {
        if (newDean.getLedFaculty() != null && newDean.getLedFaculty() != this) {
            throw new DomainException(newDean.getName() + " уже руководит факультетом "
                    + newDean.getLedFaculty().getName());
        }
        if (dean != null) {
            dean.setLedFaculty(null);
        }
        dean = newDean;
        newDean.setLedFaculty(this);
    }

    /** Замена объекта декана без смены человека (оформление преподавателем). */
    void replaceDean(Employee predecessor, Employee successor) {
        predecessor.setLedFaculty(null);
        dean = successor;
        successor.setLedFaculty(this);
    }
}
