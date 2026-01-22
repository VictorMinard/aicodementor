package fr.uge.aicodementor.mapper;

import fr.uge.aicodementor.entity.ExerciseEntity;
import fr.uge.aicodementor.entity.StudentEntity;
import fr.uge.aicodementor.entity.SubmissionEntity;
import fr.uge.aicodementor.DTO.SubmissionCreateDTO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SubmissionMapperTest {

    @Test
    void testEntityToSubmission() {
        var exercise = new ExerciseEntity();
        exercise.setId(10L);
        var student = new StudentEntity();
        student.setId(20L);

        var entity = new SubmissionEntity();
        entity.setId(1L);
        entity.setExercise(exercise);
        entity.setStudent(student);
        entity.setFinished(true);
        entity.setSolutionSend("Solution");

        var result = SubmissionMapper.entityToSubmission(entity);
        assertEquals(1L, result.id());
        assertEquals(10L, result.exerciseID());
        assertEquals(20L, result.studentID());
        assertTrue(result.finished());
        assertEquals("Solution", result.solutionSend());
    }

    @Test
    void testSubmissionToEntity() {
        var submission = new SubmissionCreateDTO(10L, 20L, false, "Hello");

        var exercise = new ExerciseEntity();
        var student = new StudentEntity();

        var entity = SubmissionMapper.submissionCreateToEntity(submission, exercise, student);

        assertEquals(exercise, entity.getExercise());
        assertEquals(student, entity.getStudent());
        assertFalse(entity.isFinished());
        assertEquals("Hello", entity.getSolutionSend());
    }
}
