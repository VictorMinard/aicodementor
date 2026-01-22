package fr.uge.aicodementor.restService;

import fr.uge.aicodementor.entity.Difficulty;
import fr.uge.aicodementor.entity.TeacherEntity;
import fr.uge.aicodementor.DTO.ExerciseCreateDTO;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertFalse;

@QuarkusTest
@Transactional
class ExerciseServiceTest {

    @Inject
    ExerciseService exerciseService;

    @Inject
    TeacherService teacherService;

    TeacherEntity createTeacher() {
        var teacher = new TeacherEntity();
        teacher.setFirstName("Victor");
        teacher.setLastName("Minard");
        teacherService.createTeacher(teacher);
        return teacher;
    }

    @Test
    void testCreateAndFindExercise() {
        var teacher = createTeacher();
        var exercise = new ExerciseCreateDTO(
                "Ex1",
                "Desc",
                "assert true",
                Difficulty.L1,
                true,
                "template",
                "solution",
                "concept",
                teacher.getId());
        var entity = exerciseService.createExercise(exercise);
        assertNotNull(entity.getId());
        assertEquals(teacher.getId(), entity.getTeacher().getId());

        var found = exerciseService.findById(entity.getId());
        assertTrue(found.isPresent());
    }
    @Test
    void testListAllExercises() {
        var teacher = createTeacher();
        var initialSize = exerciseService.listAllExercises().size();
        exerciseService.createExercise(new ExerciseCreateDTO(
                "Ex1",
                "Desc",
                "assert true",
                Difficulty.L1,
                true,
                "template",
                "solution",
                "concept",
                teacher.getId()));

        var list = exerciseService.listAllExercises();
        assertEquals(initialSize + 1, list.size());
    }


    @Test
    void testDeleteExercise() {
        var teacher = createTeacher();
        var entity = exerciseService.createExercise(new ExerciseCreateDTO(
                "Ex1",
                "Desc",
                "assert true",
                Difficulty.L1,
                true,
                "template",
                "solution",
                "concept",
                teacher.getId()));
        boolean deleted = exerciseService.deleteExercise(entity.getId());
        assertTrue(deleted);
        assertFalse(exerciseService.findById(entity.getId()).isPresent());
    }
}
