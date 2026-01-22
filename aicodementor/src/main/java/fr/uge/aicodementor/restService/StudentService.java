package fr.uge.aicodementor.restService;

import fr.uge.aicodementor.entity.StudentEntity;
import fr.uge.aicodementor.DTO.StudentDTO;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service class for managing students.
 * <p>
 * Provides methods to list, create, retrieve, update, and delete students.
 * </p>
 */
@ApplicationScoped
@Transactional
public class StudentService {

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Retrieves all students from the database.
     *
     * @return a list of StudentEntity objects
     */
    public List<StudentEntity> listAllStudents() {
        return entityManager.createQuery("SELECT s from StudentEntity s", StudentEntity.class)
                .getResultList();
    }

    /**
     * Creates a new student in the database.
     * <p>
     * If a student with the same first and last name exists, returns the existing student.
     * If the address is null, sets it to "Non spécifié".
     * </p>
     *
     * @param studentEntity the student entity to create
     * @return the created or existing StudentEntity
     */
    public StudentEntity createStudent(StudentEntity studentEntity) {
        StudentEntity existingStudent = findByNames(
                studentEntity.getFirstName(),
                studentEntity.getLastName()
        );

        if (existingStudent != null) {
            return existingStudent;
        }

        if (studentEntity.getAddress() == null) {
            studentEntity.setAddress("Non spécifié");
        }

        entityManager.persist(studentEntity);
        return studentEntity;
    }

    /**
     * Finds a student by ID.
     *
     * @param id the ID of the student
     * @return an Optional containing the StudentEntity if found, or empty if not
     */
    public Optional<StudentEntity> findById(Long id) {
        return Optional.ofNullable(entityManager.find(StudentEntity.class, id));
    }

    /**
     * Updates an existing student.
     *
     * @param id      the ID of the student to update
     * @param student the StudentDTO containing updated data
     * @return the updated StudentEntity, or null if the student does not exist
     */
    public StudentEntity updateStudent(Long id, StudentDTO student) {
        var entity = entityManager.find(StudentEntity.class, id);
        if (entity == null) return null;

        entity.setFirstName(student.firstName());
        entity.setLastName(student.lastName());
        entity.setAddress(student.address());

        return entity;
    }

    /**
     * Deletes a student by ID.
     *
     * @param id the ID of the student to delete
     * @return true if deleted, false if the student was not found
     */
    public boolean deleteStudent(Long id) {
        var entity = entityManager.find(StudentEntity.class, id);
        if (entity == null) return false;

        entityManager.remove(entity);
        return true;
    }

    /**
     * Finds a student by first name and last name.
     *
     * @param firstName the first name of the student
     * @param lastName  the last name of the student
     * @return the StudentEntity if found, or null if not found
     */
    public StudentEntity findByNames(String firstName, String lastName) {
        try {
            return entityManager.createQuery(
                            "SELECT s FROM StudentEntity s WHERE s.firstName = :fn AND s.lastName = :ln",
                            StudentEntity.class)
                    .setParameter("fn", firstName)
                    .setParameter("ln", lastName)
                    .getSingleResult();
        } catch (NoResultException e) {
            // The student does not exist, return null.
            return null;
        }
    }
}
