package university.model;

/** Сотрудник университета. */
public abstract class Employee {

    /** Общее число сотрудников. */
    private static int counter = 0;

    private final int ssNo;
    private final String name;
    private final String email;
    private Faculty ledFaculty;

    protected Employee(int ssNo, String name, String email) {
        if (ssNo <= 0) {
            throw new DomainException("Социальный код должен быть положительным числом");
        }
        this.ssNo = ssNo;
        this.name = Checks.text(name, "Имя сотрудника");
        this.email = Checks.email(email);
        counter++;
    }

    public static int getCounter() {
        return counter;
    }

    public int getSsNo() {
        return ssNo;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public Faculty getLedFaculty() {
        return ledFaculty;
    }

    public abstract String getPosition();

    public String describe() {
        String text = getPosition() + ": " + name + " (соц. код " + ssNo + ", " + email + ")";
        if (ledFaculty != null) {
            text += "\n  Декан факультета: " + ledFaculty.getName();
        }
        return text;
    }

    void setLedFaculty(Faculty faculty) {
        this.ledFaculty = faculty;
    }

    /** Исключает объект из общего числа сотрудников. */
    void release() {
        counter--;
    }
}
