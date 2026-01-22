package fr.uge.aicodementor.DTO;

/**
 * Data Transfer Object (DTO) representing a student with all its details.
 *
 * @param id        the unique identifier of the student
 * @param lastName  the last name of the student
 * @param firstName the first name of the student
 * @param address   the address of the student
 */
public record StudentDTO(
        long id,
        String lastName,
        String firstName,
        String address
) {
}
