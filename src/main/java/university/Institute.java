package university;

public class Institute {
    private final String name;
    private final String address;
    private Faculty faculty;
    public Institute(String name, String address) {
        this.name = University.requireText(name); this.address = University.requireText(address);
    }
    public String getName() { return name; }
    public String getAddress() { return address; }
    synchronized void attachToFaculty(Faculty owner) {
        if (faculty != null && faculty != owner)
            throw new IllegalArgumentException("Кафедра уже принадлежит другому факультету");
        faculty = owner;
    }
    public String toString() { return name + " (" + address + ")"; }
}
