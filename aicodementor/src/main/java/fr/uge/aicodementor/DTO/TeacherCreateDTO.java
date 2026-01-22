package fr.uge.aicodementor.DTO;

/**
 * Data Transfer Object (DTO) representing the information needed to create a teacher.
 *
 * @param lastName  the last name of the teacher
 * @param firstName the first name of the teacher
 */
public record TeacherCreateDTO(
        String lastName,
        String firstName
) {
}
