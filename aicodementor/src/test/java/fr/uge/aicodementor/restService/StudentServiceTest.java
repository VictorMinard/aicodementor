package fr.uge.aicodementor.restService;

import fr.uge.aicodementor.entity.StudentEntity;
import fr.uge.aicodementor.DTO.StudentDTO;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@QuarkusTest
public class StudentServiceTest {

    @Inject
    StudentService service;

    @Test
    @Transactional
    void testCreateStudent() {
        var entity = new StudentEntity();
        entity.setFirstName("Victor");
        entity.setLastName("Minard");
        entity.setAddress("Paris");

        var created = service.createStudent(entity);
        assertNotNull(created.getId());
        assertEquals("Victor", created.getFirstName());
        assertEquals("Minard", created.getLastName());
        assertEquals("Paris", created.getAddress());
    }

    @Test
    @Transactional
    void testFindById() {
        var entity = new StudentEntity();
        entity.setFirstName("Victor");
        entity.setLastName("Minard");
        entity.setAddress("Paris");

        var created = service.createStudent(entity);
        var found = service.findById(created.getId()).orElseThrow();
        assertEquals("Victor", found.getFirstName());
    }

    @Test
    @Transactional
    void testUpdateStudent() {
        var entity = new StudentEntity();
        entity.setFirstName("Victor");
        entity.setLastName("Minard");
        entity.setAddress("Paris");

        var created = service.createStudent(entity);
        var update = new StudentDTO(created.getId(), "Forax", "Remi", "Mars");
        var updated = service.updateStudent(created.getId(), update);
        assertEquals("Forax", updated.getLastName());
        assertEquals("Mars", updated.getAddress());
    }

    @Test
    @Transactional
    void testDeleteStudent() {
        var entity = new StudentEntity();
        entity.setFirstName("Victor");
        entity.setLastName("Minard");
        entity.setAddress("Paris");

        var created = service.createStudent(entity);
        boolean deleted = service.deleteStudent(created.getId());
        assertTrue(deleted);
        assertTrue(service.findById(created.getId()).isEmpty());
    }

    @Test
    @Transactional
    void testListAllStudent() {
        var student1 = new StudentEntity();
        student1.setFirstName("Victor");
        student1.setLastName("Minard");
        student1.setAddress("Paris");
        service.createStudent(student1);

        var student2 = new StudentEntity();
        student2.setFirstName("Harry");
        student2.setLastName("Potter");
        student2.setAddress("Hogwarts");
        service.createStudent(student2);

        var list = service.listAllStudents();
        assertTrue(list.stream().anyMatch(s -> "Victor".equals(s.getFirstName())));
        assertTrue(list.stream().anyMatch(s -> "Harry".equals(s.getFirstName())));
    }
}
