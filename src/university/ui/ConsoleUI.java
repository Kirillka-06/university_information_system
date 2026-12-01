package university.ui;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;

import university.model.DomainException;
import university.model.University;

/** Консольный интерфейс: ввод и вывод данных. */
public class ConsoleUI {

    private static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT);

    private static final String MENU = String.join("\n",
            "",
            "=== Университетская информационная система ===",
            "Административный сотрудник:",
            "  2  Принять научного сотрудника        3  Принять административного сотрудника",
            "  4  Прикрепить к кафедре               5  Создать факультет",
            "  6  Назначить декана                   7  Создать кафедру",
            "  8  Создать проект                     9  Оформить участие в проекте",
            " 10  Назначить курс                    11  Зарегистрировать курс",
            " 12  Проверить целостность данных",
            "Любой сотрудник:",
            " 13  Структура университета            14  Карточка сотрудника",
            "Декан:  15  Отчёт по факультету",
            "Научный сотрудник:  16  Мои проекты",
            "Преподаватель:      17  Мои курсы",
            "  0  Выход");

    private final University university;
    private final BufferedReader in;
    private final PrintStream out;
    private final boolean echo;

    /**
     * @param echo печатать введённые строки (нужно, когда ввод читается из файла)
     */
    public ConsoleUI(University university, BufferedReader in, PrintStream out, boolean echo) {
        this.university = university;
        this.in = in;
        this.out = out;
        this.echo = echo;
    }

    /** Главный цикл: пункт меню равен номеру прецедента использования. */
    public void run() {
        out.println(MENU);
        while (true) {
            String command = readLine("\nКоманда (? - меню)");
            if (command == null || command.equals("0")) {
                out.println("Работа завершена.");
                return;
            }
            try {
                execute(command);
            } catch (DomainException e) {
                out.println("Ошибка: " + e.getMessage());
            } catch (NumberFormatException e) {
                out.println("Ошибка: ожидалось число");
            } catch (DateTimeParseException e) {
                out.println("Ошибка: дата вводится в формате дд.мм.гггг");
            }
        }
    }

    private void execute(String command) {
        switch (command) {
            case "?": out.println(MENU); break;
            case "2": hireResearchAssociateDialog(); break;
            case "3": hireAdministrativeEmployeeDialog(); break;
            case "4": attachToInstituteDialog(); break;
            case "5": createFacultyDialog(); break;
            case "6": appointDeanDialog(); break;
            case "7": createInstituteDialog(); break;
            case "8": createProjectDialog(); break;
            case "9": registerParticipationDialog(); break;
            case "10": assignCourseDialog(); break;
            case "11": createCourseDialog(readInt("Номер курса")); break;
            case "12": checkIntegrityDialog(); break;
            case "13": showStructure(); break;
            case "14": showEmployee(); break;
            case "15": showFacultyReport(); break;
            case "16": showParticipations(); break;
            case "17": showCourses(); break;
            default: out.println("Неизвестная команда: " + command);
        }
    }

    public void hireResearchAssociateDialog() {
        int ssNo = readInt("Социальный код");
        String name = read("Имя");
        String email = read("E-mail");
        String field = read("Область исследований");
        String institute = read("Кафедра");
        university.hireResearchAssociate(ssNo, name, email, field, institute);
        out.println("Научный сотрудник принят и прикреплён к кафедре.");
    }

    public void hireAdministrativeEmployeeDialog() {
        int ssNo = readInt("Социальный код");
        String name = read("Имя");
        String email = read("E-mail");
        university.hireAdministrativeEmployee(ssNo, name, email);
        out.println("Административный сотрудник принят.");
    }

    public void attachToInstituteDialog() {
        int ssNo = readInt("Социальный код");
        String institute = read("Кафедра");
        university.attachToInstitute(ssNo, institute);
        out.println("Сотрудник прикреплён к кафедре.");
    }

    public void createFacultyDialog() {
        String faculty = read("Название факультета");
        int dean = readInt("Социальный код декана");
        String institute = read("Название первой кафедры");
        String address = read("Адрес кафедры");
        university.createFaculty(faculty, dean, institute, address);
        out.println("Факультет создан, декан назначен.");
    }

    public void appointDeanDialog() {
        String faculty = read("Название факультета");
        int ssNo = readInt("Социальный код декана");
        university.appointDean(faculty, ssNo);
        out.println("Декан назначен.");
    }

    public void createInstituteDialog() {
        String faculty = read("Название факультета");
        String institute = read("Название кафедры");
        String address = read("Адрес кафедры");
        university.createInstitute(faculty, institute, address);
        out.println("Кафедра создана.");
    }

    public void createProjectDialog() {
        String name = read("Название проекта");
        LocalDate start = readDate("Дата начала (дд.мм.гггг)");
        LocalDate end = readDate("Дата окончания (дд.мм.гггг)");
        int ssNo = readInt("Социальный код первого участника");
        int hours = readInt("Количество часов");
        university.createProject(name, start, end, ssNo, hours);
        out.println("Проект создан, участие оформлено.");
    }

    public void registerParticipationDialog() {
        int ssNo = readInt("Социальный код");
        String project = read("Название проекта");
        int hours = readInt("Количество часов");
        university.registerParticipation(ssNo, project, hours);
        out.println("Участие в проекте оформлено.");
    }

    public void assignCourseDialog() {
        int ssNo = readInt("Социальный код");
        university.findResearchAssociate(ssNo);
        int courseId = readInt("Номер курса");
        if (!university.hasCourse(courseId)) {
            out.println("Курс не зарегистрирован. Зарегистрируйте его.");
            createCourseDialog(courseId);
        }
        university.assignCourse(ssNo, courseId);
        out.println("Курс назначен преподавателю.");
    }

    public void createCourseDialog(int courseId) {
        String name = read("Название курса");
        float hours = readFloat("Часов в неделю");
        university.createCourse(courseId, name, hours);
        out.println("Курс зарегистрирован.");
    }

    public void checkIntegrityDialog() {
        List<String> violations = university.checkIntegrity();
        if (violations.isEmpty()) {
            out.println("Нарушений не найдено.");
        }
        for (String violation : violations) {
            out.println("Нарушение: " + violation);
        }
    }

    public void showStructure() {
        out.println(university.describeStructure());
    }

    public void showEmployee() {
        out.println(university.describeEmployee(readInt("Социальный код")));
    }

    public void showFacultyReport() {
        out.println(university.describeFaculty(read("Название факультета")));
    }

    public void showParticipations() {
        out.println(university.describeParticipations(readInt("Социальный код")));
    }

    public void showCourses() {
        out.println(university.describeCourses(readInt("Социальный код")));
    }

    /** @return введённая строка или null, если ввод закончился */
    private String readLine(String prompt) {
        out.print(prompt + ": ");
        out.flush();
        try {
            String line = in.readLine();
            if (line == null) {
                out.println();
                return null;
            }
            if (echo) {
                out.println(line);
            }
            return line.trim();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private String read(String prompt) {
        String line = readLine(prompt);
        if (line == null) {
            throw new DomainException("Ввод прерван");
        }
        return line;
    }

    private int readInt(String prompt) {
        return Integer.parseInt(read(prompt));
    }

    private float readFloat(String prompt) {
        return Float.parseFloat(read(prompt).replace(',', '.'));
    }

    private LocalDate readDate(String prompt) {
        return LocalDate.parse(read(prompt), DATE);
    }
}
