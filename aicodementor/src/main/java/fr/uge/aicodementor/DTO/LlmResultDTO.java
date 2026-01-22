package fr.uge.aicodementor.DTO;

import java.util.List;

/**
 * Data Transfer Object (DTO) representing the result of a language model (LLM) generated exercise.
 *
 * @param statement    the exercise statement
 * @param difficulty   the difficulty level of the exercise
 * @param concepts     the list of concepts involved in the exercise (immutable)
 * @param codeSkeleton the code skeleton/template provided
 * @param unitTests    the unit tests for the exercise
 * @param solution     the solution code for the exercise
 */
public record LlmResultDTO(
        String statement,
        String difficulty,
        List<String> concepts,
        String codeSkeleton,
        String unitTests,
        String solution
) {
    /** Ensures the list of concepts is immutable. */
    public LlmResultDTO {
        concepts = List.copyOf(concepts);
    }
}
