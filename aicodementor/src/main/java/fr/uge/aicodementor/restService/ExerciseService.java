package fr.uge.aicodementor.restService;

import fr.uge.aicodementor.entity.Difficulty;
import fr.uge.aicodementor.entity.ExerciseEntity;
import fr.uge.aicodementor.entity.TeacherEntity;
import fr.uge.aicodementor.DTO.ExerciseDTO;
import fr.uge.aicodementor.DTO.ExerciseCreateDTO;
import fr.uge.aicodementor.mapper.ExerciseMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Service class for managing exercises.
 * Provides methods to list, create, retrieve, update, delete, and search exercises.
 */
@ApplicationScoped
@Transactional
public class ExerciseService {

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Retrieves all exercises from the database.
     *
     * @return a list of all ExerciseEntity objects
     */
    public List<ExerciseEntity> listAllExercises() {
        return entityManager.createQuery("SELECT e from ExerciseEntity e", ExerciseEntity.class)
                .getResultList();
    }

    /**
     * Creates a new exercise from the given ExerciseCreateDTO.
     *
     * @param exercise the ExerciseCreateDTO containing exercise data
     * @return the persisted ExerciseEntity
     * @throws IllegalArgumentException if the teacher specified in the DTO does not exist
     */
    public ExerciseEntity createExercise(ExerciseCreateDTO exercise) {
        TeacherEntity teacher = entityManager.find(TeacherEntity.class, exercise.teacherID());
        if (teacher == null) {
            throw new IllegalArgumentException("Teacher not found with id: " + exercise.teacherID());
        }

        var exerciseEntity = ExerciseMapper.exerciseCreateDTOToEntity(exercise, teacher);
        entityManager.persist(exerciseEntity);
        entityManager.flush();
        return exerciseEntity;
    }

    /**
     * Finds an exercise by its ID.
     *
     * @param id the ID of the exercise
     * @return an Optional containing the ExerciseEntity if found, or empty if not
     */
    public Optional<ExerciseEntity> findById(Long id) {
        return Optional.ofNullable(entityManager.find(ExerciseEntity.class, id));
    }

    /**
     * Updates an existing exercise.
     *
     * @param id       the ID of the exercise to update
     * @param exercise the ExerciseDTO containing updated data
     * @return the updated ExerciseEntity, or null if the exercise does not exist
     * @throws IllegalArgumentException if the teacher specified in the DTO does not exist
     */
    public ExerciseEntity updateExercise(Long id, ExerciseDTO exercise) {
        var entity = entityManager.find(ExerciseEntity.class, id);
        if (entity == null) return null;

        entity.setTitle(exercise.title());
        entity.setDescription(exercise.description());
        entity.setUnitTests(exercise.uniTests());
        entity.setState(exercise.state());
        entity.setTemplate(exercise.template());
        entity.setSolution(exercise.solution());

        if (exercise.difficulty() != null) {
            entity.setDifficulty(exercise.difficulty());
        }
        if (exercise.teacherID() != 0) {
            TeacherEntity teacher = entityManager.find(TeacherEntity.class, exercise.teacherID());
            if (teacher == null) {
                throw new IllegalArgumentException("Teacher not found with id: " + exercise.teacherID());
            }
            entity.setTeacher(teacher);
        }
        return entity;
    }

    /**
     * Deletes an exercise by its ID.
     *
     * @param id the ID of the exercise to delete
     * @return true if the exercise was deleted, false if it was not found
     */
    public boolean deleteExercise(Long id) {
        var entity = entityManager.find(ExerciseEntity.class, id);
        if (entity == null) return false;

        entityManager.remove(entity);
        return true;
    }

    /**
     * Finds all exercises created by a specific teacher.
     *
     * @param teacherId the ID of the teacher
     * @return a list of ExerciseEntity objects created by the teacher
     */
    public List<ExerciseEntity> findByTeacherId(Long teacherId) {
        return entityManager.createQuery("SELECT e FROM ExerciseEntity e WHERE e.teacher.id = :tid", ExerciseEntity.class)
                .setParameter("tid", teacherId)
                .getResultList();
    }

    /**
     * Searches for exercises by difficulty and/or subject.
     *
     * @param difficultyStr the difficulty filter (optional)
     * @param subject       the subject filter (optional, matches title, description, or concepts)
     * @return a list of ExerciseEntity objects matching the search criteria
     */
    public List<ExerciseEntity> searchExercises(String difficultyStr, String subject) {
        StringBuilder jpql = new StringBuilder("SELECT e FROM ExerciseEntity e WHERE 1=1");
        Difficulty difficultyEnum = null;

        if (difficultyStr != null && !difficultyStr.isBlank()) {
            try {
                difficultyEnum = Difficulty.valueOf(difficultyStr);
                jpql.append(" AND e.difficulty = :diff");
            } catch (IllegalArgumentException e) {
                return List.of();
            }
        }

        boolean hasSubject = (subject != null && !subject.isBlank());
        if (hasSubject) {
            jpql.append(" AND (LOWER(e.title) LIKE :subj OR LOWER(e.description) LIKE :subj OR LOWER(e.concepts) LIKE :subj)");
        }

        var query = entityManager.createQuery(jpql.toString(), ExerciseEntity.class);
        if (difficultyEnum != null) query.setParameter("diff", difficultyEnum);
        if (hasSubject) query.setParameter("subj", "%" + subject.toLowerCase(Locale.ROOT) + "%");

        return query.getResultList();
    }
}
