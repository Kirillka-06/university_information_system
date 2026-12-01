package university.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Университет: корневой объект системы. Все изменения данных выполняются
 * через его операции; каждая операция соответствует прецеденту использования.
 */
public class University {

    private final String name;
    private final List<Faculty> faculties = new ArrayList<>();
    private final Map<Integer, Employee> employees = new LinkedHashMap<>();
    private final List<Project> projects = new ArrayList<>();
    private final Map<Integer, Course> courses = new LinkedHashMap<>();

    public University(String name) {
        this.name = Checks.text(name, "Название университета");
    }

    public String getName() {
        return name;
    }

    public List<Faculty> getFaculties() {
        return Collections.unmodifiableList(faculties);
    }

    // ---------- UC2, UC3: приём на работу ----------

    public ResearchAssociate hireResearchAssociate(int ssNo, String employeeName, String email,
                                                   String fieldOfStudy, String instituteName) {
        requireFreeSsNo(ssNo);
        findInstitute(instituteName);
        String field = Checks.text(fieldOfStudy, "Область исследований");
        ResearchAssociate associate = new ResearchAssociate(ssNo, employeeName, email, field);
        employees.put(ssNo, associate);
        attachToInstitute(ssNo, instituteName);
        return associate;
    }

    public AdministrativeEmployee hireAdministrativeEmployee(int ssNo, String employeeName, String email) {
        requireFreeSsNo(ssNo);
        AdministrativeEmployee employee = new AdministrativeEmployee(ssNo, employeeName, email);
        employees.put(ssNo, employee);
        return employee;
    }

    // ---------- UC4: прикрепление к кафедре ----------

    public void attachToInstitute(int ssNo, String instituteName) {
        ResearchAssociate associate = findResearchAssociate(ssNo);
        Institute institute = findInstitute(instituteName);
        associate.attachTo(institute);
    }

    // ---------- UC5, UC6, UC7: структура университета ----------

    public Faculty createFaculty(String facultyName, int deanSsNo,
                                 String instituteName, String address) {
        requireFreeFacultyName(facultyName);
        requireFreeInstituteName(instituteName);
        Employee dean = findEmployee(deanSsNo);
        if (dean.getLedFaculty() != null) {
            throw new DomainException(dean.getName() + " уже руководит факультетом "
                    + dean.getLedFaculty().getName());
        }
        Faculty faculty = new Faculty(facultyName);
        faculty.addInstitute(instituteName, address);
        faculties.add(faculty);
        appointDean(faculty.getName(), deanSsNo);
        return faculty;
    }

    public void appointDean(String facultyName, int ssNo) {
        Faculty faculty = findFaculty(facultyName);
        Employee employee = findEmployee(ssNo);
        faculty.assignDean(employee);
    }

    public Institute createInstitute(String facultyName, String instituteName, String address) {
        Faculty faculty = findFaculty(facultyName);
        requireFreeInstituteName(instituteName);
        return faculty.addInstitute(instituteName, address);
    }

    // ---------- UC8, UC9: проекты ----------

    public Project createProject(String projectName, LocalDate start, LocalDate end,
                                 int ssNo, int hours) {
        requireFreeProjectName(projectName);
        findResearchAssociate(ssNo);
        Checks.positive(hours, "Количество часов");
        Project project = new Project(projectName, start, end);
        projects.add(project);
        registerParticipation(ssNo, project.getName(), hours);
        return project;
    }

    public Participation registerParticipation(int ssNo, String projectName, int hours) {
        ResearchAssociate associate = findResearchAssociate(ssNo);
        Project project = findProject(projectName);
        if (project.hasParticipant(associate)) {
            throw new DomainException(associate.getName() + " уже участвует в проекте "
                    + project.getName());
        }
        Participation participation = new Participation(associate, project, hours);
        associate.addParticipation(participation);
        project.addParticipation(participation);
        return participation;
    }

    // ---------- UC10, UC11: учебные курсы ----------

    public Course createCourse(int id, String courseName, float hours) {
        if (hasCourse(id)) {
            throw new DomainException("Курс с номером " + id + " уже существует");
        }
        Course course = new Course(id, courseName, hours);
        courses.put(id, course);
        return course;
    }

    /**
     * Назначает курс научному сотруднику. При первом назначении сотрудник
     * оформляется преподавателем.
     */
    public Lecturer assignCourse(int ssNo, int courseId) {
        ResearchAssociate associate = findResearchAssociate(ssNo);
        Course course = findCourse(courseId);
        if (associate instanceof Lecturer) {
            Lecturer lecturer = (Lecturer) associate;
            lecturer.teach(course);
            return lecturer;
        }
        Lecturer lecturer = new Lecturer(associate, course);
        associate.release();
        employees.put(ssNo, lecturer);
        return lecturer;
    }

    // ---------- UC12: контроль кратностей модели ----------

    public List<String> checkIntegrity() {
        List<String> violations = new ArrayList<>();
        if (faculties.isEmpty()) {
            violations.add("В университете нет ни одного факультета");
        }
        for (Faculty faculty : faculties) {
            for (Institute institute : faculty.getInstitutes()) {
                if (institute.getMembers().isEmpty()) {
                    violations.add("На кафедре «" + institute.getName() + "» нет научных сотрудников");
                }
            }
        }
        for (Course course : courses.values()) {
            if (course.getLecturers().isEmpty()) {
                violations.add("Курс «" + course.getName() + "» никто не ведёт");
            }
        }
        return violations;
    }

    // ---------- UC13-UC17: просмотр данных ----------

    public String describeStructure() {
        StringBuilder text = new StringBuilder("Университет: " + name);
        text.append("\nОбщее число сотрудников: ").append(Employee.getCounter());
        for (Faculty faculty : faculties) {
            text.append("\nФакультет: ").append(faculty.getName())
                .append(" (декан: ").append(faculty.getDean().getName()).append(')');
            for (Institute institute : faculty.getInstitutes()) {
                text.append("\n  Кафедра: ").append(institute.getName())
                    .append(", адрес: ").append(institute.getAddress())
                    .append(", научных сотрудников: ").append(institute.getMembers().size());
            }
        }
        return text.toString();
    }

    public String describeEmployee(int ssNo) {
        return findEmployee(ssNo).describe();
    }

    public String describeFaculty(String facultyName) {
        Faculty faculty = findFaculty(facultyName);
        StringBuilder text = new StringBuilder("Отчёт по факультету: " + faculty.getName());
        text.append("\nДекан: ").append(faculty.getDean().getName());
        for (Institute institute : faculty.getInstitutes()) {
            text.append("\nКафедра: ").append(institute.getName());
            for (ResearchAssociate associate : institute.getMembers()) {
                text.append("\n  ").append(associate.getPosition()).append(' ')
                    .append(associate.getName())
                    .append(": часов в проектах ").append(associate.getTotalProjectHours());
                if (associate instanceof Lecturer) {
                    text.append(", часов занятий в неделю ")
                        .append(((Lecturer) associate).getWeeklyTeachingHours());
                }
            }
        }
        return text.toString();
    }

    public String describeParticipations(int ssNo) {
        ResearchAssociate associate = findResearchAssociate(ssNo);
        StringBuilder text = new StringBuilder("Проекты сотрудника " + associate.getName() + ":");
        for (Participation participation : associate.getParticipations()) {
            text.append("\n  ").append(participation.getProject().describe())
                .append("; личный вклад, часов: ").append(participation.getHours());
        }
        text.append("\nВсего часов: ").append(associate.getTotalProjectHours());
        return text.toString();
    }

    public String describeCourses(int ssNo) {
        Employee employee = findEmployee(ssNo);
        if (!(employee instanceof Lecturer)) {
            throw new DomainException(employee.getName() + " не является преподавателем");
        }
        Lecturer lecturer = (Lecturer) employee;
        StringBuilder text = new StringBuilder("Курсы преподавателя " + lecturer.getName() + ":");
        for (Course course : lecturer.getCourses()) {
            text.append("\n  ").append(course.describe());
        }
        text.append("\nВсего часов в неделю: ").append(lecturer.getWeeklyTeachingHours());
        return text.toString();
    }

    // ---------- поиск ----------

    public Employee findEmployee(int ssNo) {
        Employee employee = employees.get(ssNo);
        if (employee == null) {
            throw new DomainException("Нет сотрудника с социальным кодом " + ssNo);
        }
        return employee;
    }

    public ResearchAssociate findResearchAssociate(int ssNo) {
        Employee employee = findEmployee(ssNo);
        if (!(employee instanceof ResearchAssociate)) {
            throw new DomainException(employee.getName() + " не является научным сотрудником");
        }
        return (ResearchAssociate) employee;
    }

    public Faculty findFaculty(String facultyName) {
        for (Faculty faculty : faculties) {
            if (faculty.getName().equalsIgnoreCase(facultyName.trim())) {
                return faculty;
            }
        }
        throw new DomainException("Нет факультета «" + facultyName + "»");
    }

    public Institute findInstitute(String instituteName) {
        for (Faculty faculty : faculties) {
            for (Institute institute : faculty.getInstitutes()) {
                if (institute.getName().equalsIgnoreCase(instituteName.trim())) {
                    return institute;
                }
            }
        }
        throw new DomainException("Нет кафедры «" + instituteName + "»");
    }

    public Project findProject(String projectName) {
        for (Project project : projects) {
            if (project.getName().equalsIgnoreCase(projectName.trim())) {
                return project;
            }
        }
        throw new DomainException("Нет проекта «" + projectName + "»");
    }

    public boolean hasCourse(int id) {
        return courses.containsKey(id);
    }

    public Course findCourse(int id) {
        Course course = courses.get(id);
        if (course == null) {
            throw new DomainException("Нет курса с номером " + id);
        }
        return course;
    }

    // ---------- проверки уникальности ----------

    private void requireFreeSsNo(int ssNo) {
        if (employees.containsKey(ssNo)) {
            throw new DomainException("Социальный код " + ssNo + " уже используется");
        }
    }

    private void requireFreeFacultyName(String facultyName) {
        for (Faculty faculty : faculties) {
            if (faculty.getName().equalsIgnoreCase(facultyName.trim())) {
                throw new DomainException("Факультет «" + facultyName + "» уже существует");
            }
        }
    }

    private void requireFreeInstituteName(String instituteName) {
        for (Faculty faculty : faculties) {
            for (Institute institute : faculty.getInstitutes()) {
                if (institute.getName().equalsIgnoreCase(instituteName.trim())) {
                    throw new DomainException("Кафедра «" + instituteName + "» уже существует");
                }
            }
        }
    }

    private void requireFreeProjectName(String projectName) {
        for (Project project : projects) {
            if (project.getName().equalsIgnoreCase(projectName.trim())) {
                throw new DomainException("Проект «" + projectName + "» уже существует");
            }
        }
    }
}
