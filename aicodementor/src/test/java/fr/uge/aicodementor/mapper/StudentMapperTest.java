package fr.uge.aicodementor.mapper;

import fr.uge.aicodementor.entity.StudentEntity;
import fr.uge.aicodementor.DTO.StudentCreateDTO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class StudentMapperTest {


    @Test
    public void testStudentToEntity() {
        var student = new StudentCreateDTO("Durand", "Alice", "Lyon");

        var entity = StudentMapper.studentCreateDTOToEntity(student);

        assertEquals("Durand", entity.getLastName());
        assertEquals("Alice", entity.getFirstName());
        assertEquals("Lyon", entity.getAddress());
    }
    @Test
    public void testEntityToStudent() {
        var entity = new StudentEntity();
        entity.setId(1L);
        entity.setFirstName("Victor");
        entity.setLastName("Minard");
        entity.setAddress("Paris");

        var student = StudentMapper.entityToStudent(entity);

        assertEquals(1L, student.id());
        assertEquals("Minard", student.lastName());
        assertEquals("Victor", student.firstName());
        assertEquals("Paris", student.address());
    }

}
