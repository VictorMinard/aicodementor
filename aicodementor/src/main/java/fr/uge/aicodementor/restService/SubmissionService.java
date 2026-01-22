package fr.uge.aicodementor.restService;

import fr.uge.aicodementor.entity.ExerciseEntity;
import fr.uge.aicodementor.entity.StudentEntity;
import fr.uge.aicodementor.entity.SubmissionEntity;
import fr.uge.aicodementor.DTO.SubmissionDTO;
import fr.uge.aicodementor.DTO.SubmissionCreateDTO;
import fr.uge.aicodementor.mapper.SubmissionMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service class for managing submissions.
 * Provides methods to list, create, retrieve, update, and delete submissions,
 * and to retrieve submissions by student ID.
 */
@ApplicationScoped
@Transactional
public class SubmissionService {

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Retrieves all submissions from the database.
     *
     * @return a list of SubmissionEntity objects
     */
    public List<SubmissionEntity> listAllSubmissions() {
        return entityManager.createQuery("SELECT s FROM SubmissionEntity s", SubmissionEntity.class)
                .getResultList();
    }

    /**
     * Creates a new submission in the database.
     * <p>
     * Throws IllegalArgumentException if the referenced student or exercise does not exist.
     * </p>
     *
     * @param submission the SubmissionCreateDTO containing submission data
     * @return the created SubmissionEntity
     */
    public SubmissionEntity createSubmission(SubmissionCreateDTO submission) {
        var studentEntity = entityManager.find(StudentEntity.class, submission.studentID());
        var exerciseEntity = entityManager.find(ExerciseEntity.class, submission.exerciseID());
        if (studentEntity == null) {
            throw new IllegalArgumentException("Student not found with id: " + submission.studentID());
        }
        if (exerciseEntity == null) {
            throw new IllegalArgumentException("ExerciseEntity not found with id: " + submission.exerciseID());
        }
        var submissionEntity = SubmissionMapper.submissionCreateToEntity(submission, exerciseEntity, studentEntity);
        entityManager.persist(submissionEntity);
        entityManager.flush();
        return submissionEntity;
    }

    /**
     * Finds a submission by its ID.
     *
     * @param id the ID of the submission
     * @return an Optional containing the SubmissionEntity if found, or empty if not
     */
    public Optional<SubmissionEntity> findSubmissionById(Long id) {
        return Optional.ofNullable(entityManager.find(SubmissionEntity.class, id));
    }

    /**
     * Updates an existing submission.
     * <p>
     * Throws IllegalArgumentException if the referenced student or exercise does not exist.
     * </p>
     *
     * @param id         the ID of the submission to update
     * @param submission the SubmissionDTO containing updated data
     * @return the updated SubmissionEntity, or null if the submission does not exist
     */
    public SubmissionEntity updateSubmission(Long id, SubmissionDTO submission) {
        var entity = entityManager.find(SubmissionEntity.class, id);
        if (entity == null) return null;

        if (submission.exerciseID() != 0) {
            var exerciseEntity = entityManager.find(ExerciseEntity.class, submission.exerciseID());
            if (exerciseEntity == null)
                throw new IllegalArgumentException("Exercise not found with id: " + submission.exerciseID());
            entity.setExercise(exerciseEntity);
        }

        if (submission.studentID() != 0) {
            var studentEntity = entityManager.find(StudentEntity.class, submission.studentID());
            if (studentEntity == null)
                throw new IllegalArgumentException("Student not found with id: " + submission.studentID());
            entity.setStudent(studentEntity);
        }

        entity.setFinished(submission.finished());
        entity.setSolutionSend(submission.solutionSend());
        return entity;
    }

    /**
     * Deletes a submission by its ID.
     *
     * @param id the ID of the submission to delete
     * @return true if deleted, false if the submission was not found
     */
    public boolean deleteSubmission(Long id) {
        SubmissionEntity entity = entityManager.find(SubmissionEntity.class, id);
        if (entity == null) {
            return false;
        }
        entityManager.remove(entity);
        return true;
    }

    /**
     * Retrieves all submissions associated with a specific student.
     *
     * @param studentId the ID of the student
     * @return a list of SubmissionEntity objects for the student
     */
    public List<SubmissionEntity> findByStudentId(Long studentId) {
        return entityManager.createQuery(
                        "SELECT s FROM SubmissionEntity s WHERE s.student.id = :studentId", SubmissionEntity.class)
                .setParameter("studentId", studentId)
                .getResultList();
    }
}
