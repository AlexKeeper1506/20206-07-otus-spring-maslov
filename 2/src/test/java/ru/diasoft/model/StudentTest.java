package ru.diasoft.model;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class StudentTest {

    private Student student;

    @Before
    public void setUp() {
        student = new Student("John", "Doe");
    }

    @Test
    public void testStudentCreation() {
        assertNotNull(student);
        assertEquals("John", student.getFirstName());
        assertEquals("Doe", student.getLastName());
    }

    @Test
    public void testGetFullName() {
        assertEquals("John Doe", student.getFullName());
    }

    @Test
    public void testSetFirstName() {
        student.setFirstName("Jane");
        assertEquals("Jane", student.getFirstName());
        assertEquals("Jane Doe", student.getFullName());
    }

    @Test
    public void testSetLastName() {
        student.setLastName("Smith");
        assertEquals("Smith", student.getLastName());
        assertEquals("John Smith", student.getFullName());
    }

    @Test
    public void testToString() {
        assertEquals("Student: John Doe", student.toString());
    }

    @Test
    public void testEmptyConstructor() {
        Student emptyStudent = new Student();
        assertNull(emptyStudent.getFirstName());
        assertNull(emptyStudent.getLastName());
        assertEquals("null null", emptyStudent.getFullName());
    }

    @Test
    public void testStudentWithEmptyStrings() {
        Student studentWithEmpty = new Student("", "");
        assertEquals("", studentWithEmpty.getFirstName());
        assertEquals("", studentWithEmpty.getLastName());
        assertEquals(" ", studentWithEmpty.getFullName());
    }
}
