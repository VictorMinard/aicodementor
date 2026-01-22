package fr.uge.aicodementor.DTO;

/**
 * Data Transfer Object (DTO) representing the information needed to create a student.
 *
 * @param lastName  the last name of the student
 * @param firstName the first name of the student
 * @param address   the address of the student
 */
public record StudentCreateDTO(
        String lastName,
        String firstName,
        String address
) {
}
