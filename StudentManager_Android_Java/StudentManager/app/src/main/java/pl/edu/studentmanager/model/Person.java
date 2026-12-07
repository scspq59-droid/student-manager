package pl.edu.studentmanager.model;

/** Klasa abstrakcyjna demonstrująca abstrakcję i dziedziczenie. */
public abstract class Person {
    protected String firstName;
    protected String lastName;

    protected Person(String firstName, String lastName) {
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public abstract String getDisplayName();
}
