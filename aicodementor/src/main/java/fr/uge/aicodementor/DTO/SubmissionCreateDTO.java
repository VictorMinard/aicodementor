package fr.uge.aicodementor.DTO;

/**
 * Data Transfer Object (DTO) representing the information needed to create a submission.
 *
 * @param exerciseID   the identifier of the exercise being submitted
 * @param studentID    the identifier of the student making the submission
 * @param finished     true if the submission is marked as finished, false otherwise
 * @param solutionSend the solution code submitted by the student
 */
public record SubmissionCreateDTO(
        long exerciseID,
        long studentID,
        boolean finished,
        String solutionSend
) {
}
