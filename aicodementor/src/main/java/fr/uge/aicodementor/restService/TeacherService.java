package fr.uge.aicodementor.restService;

import fr.uge.aicodementor.entity.TeacherEntity;
import fr.uge.aicodementor.DTO.TeacherDTO;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service class for managing teachers.
 * Provides methods to create, retrieve, update, delete teachers,
 * and to find a teacher by first and last name.
 */
@ApplicationScoped
@Transactional
public class TeacherService {

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Retrieves all teachers from the database.
     *
     * @return a list of TeacherEntity objects
     */
    public List<TeacherEntity> listAllTeacher() {
        return entityManager.createQuery("SELECT t from TeacherEntity t", TeacherEntity.class)
                .getResultList();
    }

    /**
     * Persists a new teacher in the database.
     *
     * @param teacherEntity the TeacherEntity to create
     * @return the created TeacherEntity
     */
    public TeacherEntity createTeacher(TeacherEntity teacherEntity) {
        entityManager.persist(teacherEntity);
        entityManager.flush();
        return teacherEntity;
    }

    /**
     * Finds a teacher by ID.
     *
     * @param id the ID of the teacher
     * @return an Optional containing the TeacherEntity if found, or empty if not
     */
    public Optional<TeacherEntity> findTeacherById(Long id) {
        return Optional.ofNullable(entityManager.find(TeacherEntity.class, id));
    }

    /**
     * Updates an existing teacher's information.
     *
     * @param id          the ID of the teacher to update
     * @param teacherData the TeacherDTO containing updated data
     * @return the updated TeacherEntity, or null if the teacher does not exist
     */
    public TeacherEntity updateTeacher(Long id, TeacherDTO teacherData) {
        TeacherEntity entity = entityManager.find(TeacherEntity.class, id);
        if (entity == null) {
            return null;
        }
        entity.setFirstName(teacherData.firstName());
        entity.setLastName(teacherData.lastName());
        return entity;
    }

    /**
     * Deletes a teacher by ID.
     *
     * @param id the ID of the teacher to delete
     * @return true if the teacher was deleted, false if the teacher was not found
     */
    public boolean deleteTeacher(Long id) {
        TeacherEntity entity = entityManager.find(TeacherEntity.class, id);
        if (entity == null) {
            return false;
        }
        entityManager.remove(entity);
        return true;
    }

    /**
     * Finds a teacher by first name and last name.
     *
     * @param firstName the first name of the teacher
     * @param lastName  the last name of the teacher
     * @return an Optional containing the TeacherEntity if found, or empty if not
     */
    public Optional<TeacherEntity> findByInfo(String firstName, String lastName) {
        return entityManager.createQuery(
                        "SELECT t FROM TeacherEntity t WHERE t.firstName = :fn AND t.lastName = :ln",
                        TeacherEntity.class)
                .setParameter("fn", firstName)
                .setParameter("ln", lastName)
                .getResultStream()
                .findFirst();
    }
}
