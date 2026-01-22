package fr.uge.aicodementor.mapper;

import fr.uge.aicodementor.entity.ExerciseEntity;
import fr.uge.aicodementor.entity.StudentEntity;
import fr.uge.aicodementor.entity.SubmissionEntity;
import fr.uge.aicodementor.DTO.SubmissionDTO;
import fr.uge.aicodementor.DTO.SubmissionCreateDTO;

import java.util.Objects;

/**
 * Utility class for mapping between SubmissionEntity and its DTOs.
 * Provides methods to convert from entity to DTO and from SubmissionCreateDTO to entity.
 */
public class SubmissionMapper {

    /**
     * Converts a SubmissionEntity to a SubmissionDTO.
     *
     * @param submissionEntity the SubmissionEntity to convert; must not be null
     * @return the corresponding SubmissionDTO
     * @throws NullPointerException if {@code submissionEntity} is null
     */
    public static SubmissionDTO entityToSubmission(SubmissionEntity submissionEntity) {
        Objects.requireNonNull(submissionEntity);
        return new SubmissionDTO(
                submissionEntity.getId(),
                submissionEntity.getExercise().getId(),
                submissionEntity.getStudent().getId(),
                submissionEntity.isFinished(),
                submissionEntity.getSolutionSend()
        );
    }

    /**
     * Converts a SubmissionCreateDTO to a SubmissionEntity, associating it with the given exercise and student.
     *
     * @param submission      the SubmissionCreateDTO containing submission data; must not be null
     * @param exerciseEntity  the ExerciseEntity associated with the submission; must not be null
     * @param studentEntity   the StudentEntity associated with the submission; must not be null
     * @return a new SubmissionEntity populated with data from the DTO and associations
     * @throws NullPointerException if any of the arguments are null
     */
    public static SubmissionEntity submissionCreateToEntity(
            SubmissionCreateDTO submission,
            ExerciseEntity exerciseEntity,
            StudentEntity studentEntity
    ) {
        Objects.requireNonNull(submission);
        Objects.requireNonNull(exerciseEntity);
        Objects.requireNonNull(studentEntity);

        var submissionEntity = new SubmissionEntity();
        submissionEntity.setExercise(exerciseEntity);
        submissionEntity.setStudent(studentEntity);
        submissionEntity.setFinished(submission.finished());
        submissionEntity.setSolutionSend(submission.solutionSend());
        return submissionEntity;
    }
}
