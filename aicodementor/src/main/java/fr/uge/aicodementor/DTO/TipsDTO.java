package fr.uge.aicodementor.DTO;

/**
 * Data Transfer Object (DTO) representing tips or hints for an exercise.
 *
 * @param statement the textual explanation or hint
 * @param code      the related code snippet
 * @param errors    any associated errors or common mistakes
 */
public record TipsDTO(
        String statement,
        String code,
        String errors
) {
}
