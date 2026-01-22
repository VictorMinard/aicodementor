package fr.uge.aicodementor.restService;

import fr.uge.aicodementor.entity.ExerciseEntity;
import fr.uge.aicodementor.DTO.ExerciseCreateDTO;
import fr.uge.aicodementor.DTO.ExerciseDTO;
import fr.uge.aicodementor.mapper.ExerciseMapper;
import io.smallrye.common.annotation.RunOnVirtualThread;
import jakarta.ws.rs.*;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.inject.Inject;

import java.net.URI;
import java.util.List;

/**
 * REST resource for managing exercises.
 * Provides endpoints to create, read, update, delete, and search exercises.
 * Responses are returned in JSON format.
 */
@Path("/exercises")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RunOnVirtualThread
public class ExerciseResource {

    @Inject
    ExerciseService exerciseService;

    /**
     * Retrieves the list of all exercises.
     *
     * @return a list of ExerciseDTO objects representing all exercises
     */
    @GET
    public List<ExerciseDTO> getListAll() {
        return exerciseService.listAllExercises().stream()
                .map(ExerciseMapper::entityToExercise)
                .toList();
    }

    /**
     * Creates a new exercise from the given ExerciseCreateDTO.
     *
     * @param exercise the ExerciseCreateDTO containing exercise data
     * @return a Response with status 201 Created and the created ExerciseDTO,
     *         or 400 Bad Request if the input is invalid
     */
    @POST
    @Transactional
    public Response create(ExerciseCreateDTO exercise) {
        try {
            var createdEntity = exerciseService.createExercise(exercise);
            var createdExercise = ExerciseMapper.entityToExercise(createdEntity);
            return Response.created(URI.create("/exercises/" + createdExercise.id()))
                    .entity(createdExercise)
                    .build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(e.getMessage())
                    .build();
        }
    }

    /**
     * Retrieves an exercise by its ID.
     *
     * @param id the identifier of the exercise
     * @return a Response containing the ExerciseDTO if found, or 404 Not Found if not
     */
    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") Long id) {
        return exerciseService.findById(id)
                .map(ExerciseMapper::entityToExercise)
                .map(Response::ok)
                .orElse(Response.status(Response.Status.NOT_FOUND))
                .build();
    }

    /**
     * Updates an existing exercise.
     *
     * @param id   the ID of the exercise to update
     * @param json the ExerciseDTO containing updated data
     * @return a Response with the updated ExerciseDTO, or 404 Not Found if the exercise does not exist
     */
    @PUT
    @Path("/{id}")
    @Transactional
    public Response update(@PathParam("id") Long id, ExerciseDTO json) {
        var updated = exerciseService.updateExercise(id, json);
        if (updated == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(ExerciseMapper.entityToExercise(updated)).build();
    }

    /**
     * Deletes an exercise by its ID.
     *
     * @param id the ID of the exercise to delete
     * @return a Response with status 204 No Content if deleted, or 404 Not Found if not found
     */
    @DELETE
    @Path("/{id}")
    @Transactional
    public Response delete(@PathParam("id") Long id) {
        boolean deleted = exerciseService.deleteExercise(id);
        if (!deleted) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.noContent().build();
    }

    /**
     * Searches for exercises by difficulty and subject.
     *
     * @param difficulty the difficulty filter (optional)
     * @param subject    the subject filter (optional)
     * @return a list of ExerciseDTO objects matching the search criteria
     */
    @GET
    @Path("/search")
    public List<ExerciseDTO> search(
            @QueryParam("difficulty") String difficulty,
            @QueryParam("subject") String subject) {
        List<ExerciseEntity> entities = exerciseService.searchExercises(difficulty, subject);
        return entities.stream()
                .map(ExerciseMapper::entityToExercise)
                .toList();
    }
}
