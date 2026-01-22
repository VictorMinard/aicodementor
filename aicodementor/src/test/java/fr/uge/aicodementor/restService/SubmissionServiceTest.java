package fr.uge.aicodementor.restService;

import fr.uge.aicodementor.entity.ExerciseEntity;
import fr.uge.aicodementor.entity.StudentEntity;
import fr.uge.aicodementor.entity.TeacherEntity;
import fr.uge.aicodementor.DTO.SubmissionDTO;
import fr.uge.aicodementor.DTO.SubmissionCreateDTO;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertFalse;

@QuarkusTest
@Transactional
class SubmissionServiceTest {


    @Inject
    SubmissionService service;

    @Inject
    EntityManager entityManager;

    @Test
    void testCreateAndFindSubmission() {
        var student = new StudentEntity();
        student.setFirstName("Victor");
        student.setLastName("Minard");
        entityManager.persist(student);

        var teacher = new TeacherEntity();
        teacher.setFirstName("Prof");
        teacher.setLastName("X");
        entityManager.persist(teacher);

        var exercise = new ExerciseEntity();
        exercise.setTitle("Exercise 1");
        exercise.setDescription("Description");
        exercise.setTeacher(teacher);
        entityManager.persist(exercise);

        var submission = new SubmissionCreateDTO(
                exercise.getId(),
                student.getId(),
                true,
                "solution"
        );

        var created = service.createSubmission(submission);
        assertNotNull(created.getId());

        var found = service.findSubmissionById(created.getId());
        assertTrue(found.isPresent());
        assertEquals(student.getId(), found.get().getStudent().getId());
        assertEquals(exercise.getId(), found.get().getExercise().getId());
    }

    @Test
    void testListAllSubmissions() {
        var listBefore = service.listAllSubmissions().size();

        var student = new StudentEntity();
        student.setFirstName("Victor");
        student.setLastName("Minard");
        entityManager.persist(student);

        var teacher = new TeacherEntity();
        teacher.setFirstName("Prof");
        teacher.setLastName("X");
        entityManager.persist(teacher);

        var exercise = new ExerciseEntity();
        exercise.setTitle("Exercise 1");
        exercise.setDescription("Description");
        exercise.setTeacher(teacher);
        entityManager.persist(exercise);

        var submission = new SubmissionCreateDTO(exercise.getId(), student.getId(), false, "");
        service.createSubmission(submission);

        var listAfter = service.listAllSubmissions();
        assertEquals(listBefore + 1, listAfter.size());
    }

    @Test
    @Transactional
    void testUpdateSubmission() {
        var student = new StudentEntity();
        student.setFirstName("Victor");
        student.setLastName("Minard");
        entityManager.persist(student);
        entityManager.flush();

        var teacher = new TeacherEntity();
        teacher.setFirstName("Prof");
        teacher.setLastName("Forax");
        entityManager.persist(teacher);
        entityManager.flush();

        var exercise = new ExerciseEntity();
        exercise.setTitle("Exercise 1");
        exercise.setDescription("Description");
        exercise.setTeacher(teacher);
        entityManager.persist(exercise);
        entityManager.flush();
        System.out.println("Exercise ID: " + exercise.getId());
        System.out.println("#####################################################################################");

        var createdEntity = service.createSubmission(new SubmissionCreateDTO(exercise.getId(),
                student.getId(),
                false,
                "solution"));

        var update = new SubmissionDTO(
                createdEntity.getId(),
                exercise.getId(),
                student.getId(),
                true,
                "solution"
        );

        var updated = service.updateSubmission(createdEntity.getId(), update);

        assertNotNull(updated);
        assertTrue(updated.isFinished());
        assertEquals("solution", updated.getSolutionSend());

    }

    @Test
    void testDeleteSubmission() {
        var student = new StudentEntity();
        student.setFirstName("Victor");
        student.setLastName("Minard");
        entityManager.persist(student);

        var teacher = new TeacherEntity();
        teacher.setFirstName("Prof");
        teacher.setLastName("X");
        entityManager.persist(teacher);

        var exercise = new ExerciseEntity();
        exercise.setTitle("Exercise 1");
        exercise.setDescription("Description");
        exercise.setTeacher(teacher);
        entityManager.persist(exercise);

        var submission = service.createSubmission(new SubmissionCreateDTO(exercise.getId(), student.getId(), false, ""));
        boolean deleted = service.deleteSubmission(submission.getId());
        assertTrue(deleted);

        var found = service.findSubmissionById(submission.getId());
        assertFalse(found.isPresent());
    }

    @Test
    void testFindByStudentId() {
        var student = new StudentEntity();
        student.setFirstName("Victor");
        student.setLastName("Minard");
        entityManager.persist(student);

        var teacher = new TeacherEntity();
        teacher.setFirstName("Prof");
        teacher.setLastName("X");
        entityManager.persist(teacher);

        var exercise = new ExerciseEntity();
        exercise.setTitle("Exercise 1");
        exercise.setDescription("Description");
        exercise.setTeacher(teacher);
        entityManager.persist(exercise);

        service.createSubmission(new SubmissionCreateDTO(exercise.getId(), student.getId(), true, ""));
        service.createSubmission(new SubmissionCreateDTO(exercise.getId(), student.getId(), false, ""));

        var list = service.findByStudentId(student.getId());
        assertEquals(2, list.size());
    }
}
