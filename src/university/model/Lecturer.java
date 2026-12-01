package university.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Преподаватель: научный сотрудник, который ведёт учебные курсы. */
public class Lecturer extends ResearchAssociate {

    private final List<Course> courses = new ArrayList<>();

    Lecturer(ResearchAssociate source, Course firstCourse) {
        super(source.getSsNo(), source.getName(), source.getEmail(), source.getFieldOfStudy());
        source.handOverTo(this);
        teach(firstCourse);
    }

    public List<Course> getCourses() {
        return Collections.unmodifiableList(courses);
    }

    public float getWeeklyTeachingHours() {
        float total = 0;
        for (Course course : courses) {
            total += course.getHours();
        }
        return total;
    }

    @Override
    public String getPosition() {
        return "Преподаватель";
    }

    @Override
    public String describe() {
        StringBuilder text = new StringBuilder(super.describe());
        for (Course course : courses) {
            text.append("\n  Курс: ").append(course.describe());
        }
        return text.toString();
    }

    void teach(Course course) {
        if (courses.contains(course)) {
            throw new DomainException("Преподаватель уже ведёт курс " + course.getName());
        }
        courses.add(course);
        course.addLecturer(this);
    }
}
