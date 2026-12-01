package university.model;

/** Сотрудник административного персонала. */
public class AdministrativeEmployee extends Employee {

    AdministrativeEmployee(int ssNo, String name, String email) {
        super(ssNo, name, email);
    }

    @Override
    public String getPosition() {
        return "Административный сотрудник";
    }
}
