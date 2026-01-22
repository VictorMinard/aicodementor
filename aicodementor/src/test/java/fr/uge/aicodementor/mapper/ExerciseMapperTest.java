package fr.uge.aicodementor.mapper;

import fr.uge.aicodementor.entity.Difficulty;
import fr.uge.aicodementor.entity.ExerciseEntity;
import fr.uge.aicodementor.entity.TeacherEntity;
import fr.uge.aicodementor.DTO.ExerciseCreateDTO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ExerciseMapperTest {

    @Test
    void testEntityToExercise() {
        TeacherEntity teacher = new TeacherEntity();
        teacher.setId(1L);
        teacher.setFirstName("Victor");
        teacher.setLastName("Minard");

        ExerciseEntity entity = new ExerciseEntity();
        entity.setId(1L);
        entity.setTitle("Ex1");
        entity.setDescription("Description");
        entity.setUnitTests("true");
        entity.setDifficulty(Difficulty.L1);
        entity.setState(true);
        entity.setTemplate("template");
        entity.setSolution("solution");
        entity.setTeacher(teacher);

        var exercise = ExerciseMapper.entityToExercise(entity);

        assertEquals(entity.getId(), exercise.id());
        assertEquals(entity.getTitle(), exercise.title());
        assertEquals(entity.getTeacher().getId(), exercise.teacherID());
    }


    @Test
    void testExerciseToEntity() {
        var exercise = new ExerciseCreateDTO(
                "Ex1",
                "Desc",
                "assert true",
                Difficulty.L1,
                true,
                "template",
                "solution",
                "concept",
                1L);

        TeacherEntity teacher = new TeacherEntity();
        teacher.setId(exercise.teacherID());
        teacher.setFirstName("Victor");
        teacher.setLastName("Minard");

        ExerciseEntity entity = ExerciseMapper.exerciseCreateDTOToEntity(exercise, teacher);

        assertNull(entity.getId());
        assertEquals(exercise.title(), entity.getTitle());
        assertEquals(exercise.teacherID(), entity.getTeacher().getId());
    }
}
