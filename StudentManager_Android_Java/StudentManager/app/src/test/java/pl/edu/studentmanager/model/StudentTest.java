package pl.edu.studentmanager.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class StudentTest {
    @Test public void validStudentHasDisplayName() {
        Student s = new Student(1, "Anna", "Kowalska", "anna@example.com", "Informatyka", false);
        assertEquals("Anna Kowalska", s.getDisplayName());
        assertEquals("anna@example.com", s.getEmail());
    }

    @Test public void rejectsEmptyName() {
        assertFalse(Student.isValid("", "Kowalski", "a@b.pl", "Informatyka"));
    }

    @Test public void rejectsInvalidEmail() {
        assertFalse(Student.isValid("Jan", "Kowalski", "niepoprawny", "Informatyka"));
    }

    @Test public void acceptsCompleteStudent() {
        assertTrue(Student.isValid("Jan", "Kowalski", "jan@example.com", "Informatyka"));
    }
}
