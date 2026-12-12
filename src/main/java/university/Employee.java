package university;

public abstract class Employee {
    private final String socialSecurityNumber;
    private final String name;
    private final String email;
    private volatile University university;

    protected Employee(String socialSecurityNumber, String name, String email) {
        this.socialSecurityNumber = University.requireText(socialSecurityNumber);
        this.name = University.requireText(name);
        this.email = University.requireText(email);
        if (!email.contains("@")) throw new IllegalArgumentException("Некорректный email");
    }
    public String getSocialSecurityNumber() { return socialSecurityNumber; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    University getUniversity() { return university; }
    synchronized void registerWith(University owner) {
        if (university != null && university != owner)
            throw new IllegalArgumentException("Сотрудник уже зарегистрирован в другом университете");
        university = owner;
    }
    public String toString() { return socialSecurityNumber + " | " + name + " | " + email; }
}
