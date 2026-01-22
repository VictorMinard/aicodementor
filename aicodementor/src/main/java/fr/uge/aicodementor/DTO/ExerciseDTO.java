package fr.uge.aicodementor.DTO;

import fr.uge.aicodementor.entity.Difficulty;

/**
 * Data Transfer Object (DTO) representing an exercise with all its details.
 *
 * @param id          the unique identifier of the exercise
 * @param title       the title of the exercise
 * @param description a description of the exercise
 * @param uniTests    the unit tests associated with the exercise
 * @param difficulty  the difficulty level of the exercise
 * @param state       true if the exercise is active, false otherwise
 * @param template    the template code provided to students
 * @param solution    the correct solution for the exercise
 * @param concepts    the concepts covered by the exercise
 * @param teacherID   the identifier of the teacher who created the exercise
 */
public record ExerciseDTO(
        long id,
        String title,
        String description,
        String uniTests,
        Difficulty difficulty,
        boolean state,
        String template,
        String solution,
        String concepts,
        Long teacherID
) {
}
