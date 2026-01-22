package fr.uge.aicodementor.DTO;

/**
 * Data Transfer Object (DTO) representing a teacher with all its details.
 *
 * @param id        the unique identifier of the teacher
 * @param lastName  the last name of the teacher
 * @param firstName the first name of the teacher
 */
public record TeacherDTO(
        long id,
        String lastName,
        String firstName
) {
}
