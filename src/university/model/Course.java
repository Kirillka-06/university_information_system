package university.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Учебный курс. */
public class Course {

    private final int id;
    private final String name;
    private final float hours;
    private final List<Lecturer> lecturers = new ArrayList<>();

    Course(int id, String name, float hours) {
        this.id = Checks.positive(id, "Номер курса");
        this.name = Checks.text(name, "Название курса");
        if (!(hours > 0) || Float.isInfinite(hours)) {
            throw new DomainException("Количество часов в неделю должно быть положительным");
        }
        this.hours = hours;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public float getHours() {
        return hours;
    }

    public List<Lecturer> getLecturers() {
        return Collections.unmodifiableList(lecturers);
    }

    public String describe() {
        return "[" + id + "] " + name + ", часов в неделю: " + hours;
    }

    void addLecturer(Lecturer lecturer) {
        lecturers.add(lecturer);
    }
}
