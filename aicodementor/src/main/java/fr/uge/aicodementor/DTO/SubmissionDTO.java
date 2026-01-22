package fr.uge.aicodementor.DTO;

/**
 * Data Transfer Object (DTO) representing a submission with all its details.
 *
 * @param id           the unique identifier of the submission
 * @param exerciseID   the identifier of the exercise being submitted
 * @param studentID    the identifier of the student who made the submission
 * @param finished     true if the submission is marked as finished, false otherwise
 * @param solutionSend the solution code submitted by the student
 */
public record SubmissionDTO(
        long id,
        long exerciseID,
        long studentID,
        boolean finished,
        String solutionSend
) {
}
