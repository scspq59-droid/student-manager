package pl.edu.studentmanager.model;

public class Student extends Person implements Contactable, Identifiable {
    private long id;
    private String email;
    private String course;
    private boolean deleted;

    public Student(long id, String firstName, String lastName, String email, String course, boolean deleted) {
        super(firstName, lastName);
        this.id = id;
        this.email = email;
        this.course = course;
        this.deleted = deleted;
    }

    @Override public String getDisplayName() { return firstName + " " + lastName; }
    @Override public String getEmail() { return email; }
    @Override public long getId() { return id; }
    public String getCourse() { return course; }
    public boolean isDeleted() { return deleted; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }

    public static boolean isValid(String firstName, String lastName, String email, String course) {
        return firstName != null && !firstName.trim().isEmpty()
                && lastName != null && !lastName.trim().isEmpty()
                && email != null && email.trim().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")
                && course != null && !course.trim().isEmpty();
    }
}
