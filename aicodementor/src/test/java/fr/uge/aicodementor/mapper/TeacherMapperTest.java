package fr.uge.aicodementor.mapper;

import fr.uge.aicodementor.entity.TeacherEntity;
import fr.uge.aicodementor.DTO.TeacherCreateDTO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TeacherMapperTest {


    @Test
    void testTeacherToEntity() {
        var teacher = new TeacherCreateDTO( "Minard", "Victor");
        var entity = TeacherMapper.teacherCreateDTOToEntity(teacher);

        assertEquals("Victor", entity.getFirstName());
        assertEquals("Minard", entity.getLastName());
    }

    @Test
    void testEntityToTeacher() {
        var entity = new TeacherEntity();
        entity.setId(1L);
        entity.setFirstName("Victor");
        entity.setLastName("Minard");

        var teacher = TeacherMapper.entityToTeacher(entity);
        assertEquals(1L, teacher.id());
        assertEquals("Victor", teacher.firstName());
        assertEquals("Minard", teacher.lastName());
    }
}
