package fr.uge.aicodementor.restService;

import fr.uge.aicodementor.entity.TeacherEntity;
import fr.uge.aicodementor.DTO.TeacherDTO;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
public class TeacherServiceTest {

    @Inject
    TeacherService service;

    @Test
    @Transactional
    void testCreateTeacher() {
        var entity = new TeacherEntity();
        entity.setFirstName("Victor");
        entity.setLastName("Minard");

        var created = service.createTeacher(entity);
        assertNotNull(created.getId());
        assertEquals("Victor", created.getFirstName());
        assertEquals("Minard", created.getLastName());
    }

    @Test
    @Transactional
    void testFindTeacherById() {
        var entity = new TeacherEntity();
        entity.setFirstName("Victor");
        entity.setLastName("Minard");

        var created = service.createTeacher(entity);
        var found = service.findTeacherById(created.getId());
        assertTrue(found.isPresent());
        assertEquals("Victor", found.get().getFirstName());
    }

    @Test
    @Transactional
    void testUpdateTeacher() {
        var entity = new TeacherEntity();
        entity.setFirstName("Victor");
        entity.setLastName("Minard");

        var created = service.createTeacher(entity);

        var update = new TeacherDTO(created.getId(), "Potter", "Harry");
        var updated = service.updateTeacher(created.getId(), update);

        assertEquals("Harry", updated.getFirstName());
        assertEquals("Potter", updated.getLastName());
    }

    @Test
    @Transactional
    void testDeleteTeacher() {
        var entity = new TeacherEntity();
        entity.setFirstName("Victor");
        entity.setLastName("Minard");

        var created = service.createTeacher(entity);
        var deleted = service.deleteTeacher(created.getId());
        assertTrue(deleted);
        var found = service.findTeacherById(created.getId());
        assertTrue(found.isEmpty());
    }

    @Test
    @Transactional
    void testListAllTeacher() {
        var teacher1 = new TeacherEntity();
        teacher1.setFirstName("A");
        teacher1.setLastName("a");
        service.createTeacher(teacher1);

        var teacher2 = new TeacherEntity();
        teacher2.setFirstName("B");
        teacher2.setLastName("b");
        service.createTeacher(teacher2);

        var list = service.listAllTeacher();
        assertTrue(list.size() >= 2);
    }
}
