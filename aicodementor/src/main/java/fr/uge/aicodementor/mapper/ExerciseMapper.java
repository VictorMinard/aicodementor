package fr.uge.aicodementor.mapper;

import fr.uge.aicodementor.entity.ExerciseEntity;
import fr.uge.aicodementor.entity.TeacherEntity;
import fr.uge.aicodementor.DTO.ExerciseDTO;
import fr.uge.aicodementor.DTO.ExerciseCreateDTO;

import java.util.Objects;

/**
 * Utility class for mapping between ExerciseEntity and its DTOs.
 * Provides methods to convert from entity to DTO and from ExerciseCreateDTO to entity.
 */
public class ExerciseMapper {

    /**
     * Converts an ExerciseEntity to an ExerciseDTO.
     *
     * @param exercise the ExerciseEntity to convert; must not be null
     * @return the corresponding ExerciseDTO
     * @throws NullPointerException if {@code exercise} is null
     */
    public static ExerciseDTO entityToExercise(ExerciseEntity exercise) {
        Objects.requireNonNull(exercise);
        return new ExerciseDTO(
                exercise.getId(),
                exercise.getTitle(),
                exercise.getDescription(),
                exercise.getUnitTests(),
                exercise.getDifficulty(),
                exercise.isState(),
                exercise.getTemplate(),
                exercise.getSolution(),
                exercise.getConcepts(),
                exercise.getTeacher().getId());
    }

    /**
     * Converts an ExerciseCreateDTO and its associated teacher to an ExerciseEntity.
     *
     * @param exercise the ExerciseCreateDTO containing the exercise data; must not be null
     * @param teacher  the TeacherEntity associated with the exercise; must not be null
     * @return a new ExerciseEntity populated with data from the DTO and teacher
     * @throws NullPointerException if {@code teacher} is null
     */
    public static ExerciseEntity exerciseCreateDTOToEntity(ExerciseCreateDTO exercise, TeacherEntity teacher) {
        Objects.requireNonNull(teacher);
        var exerciseEntity = new ExerciseEntity();
        exerciseEntity.setTitle(exercise.title());
        exerciseEntity.setDescription(exercise.description());
        exerciseEntity.setUnitTests(exercise.uniTests());
        exerciseEntity.setDifficulty(exercise.difficulty());
        exerciseEntity.setState(exercise.state());
        exerciseEntity.setTemplate(exercise.template());
        exerciseEntity.setSolution(exercise.solution());
        exerciseEntity.setTeacher(teacher);
        exerciseEntity.setConcepts(exercise.concepts());
        return exerciseEntity;
    }
}