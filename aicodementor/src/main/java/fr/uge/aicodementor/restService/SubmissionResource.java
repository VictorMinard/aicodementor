package fr.uge.aicodementor.restService;

import fr.uge.aicodementor.DTO.SubmissionDTO;
import fr.uge.aicodementor.DTO.SubmissionCreateDTO;
import fr.uge.aicodementor.mapper.SubmissionMapper;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.net.URI;
import java.util.List;

/**
 * REST resource for managing submissions.
 * Provides endpoints to create, read, update, and delete submissions.
 */
@Path("/submissions")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SubmissionResource {

    @Inject
    SubmissionService submissionService;

    /**
     * Retrieves all submissions.
     *
     * @return a list of SubmissionDTO objects representing all submissions
     */
    @GET
    public List<SubmissionDTO> listAll() {
        return submissionService.listAllSubmissions().stream()
                .map(SubmissionMapper::entityToSubmission)
                .toList();
    }

    /**
     * Creates a new submission.
     *
     * @param submission the SubmissionCreateDTO containing submission data
     * @return a Response with status 201 Created and the created SubmissionDTO,
     *         or 400 Bad Request if input is invalid
     */
    @POST
    @Transactional
    public Response create(SubmissionCreateDTO submission) {
        try {
            var createdEntity = submissionService.createSubmission(submission);
            var createdSubmission = SubmissionMapper.entityToSubmission(createdEntity);
            return Response.created(URI.create("/exercises/" + createdSubmission.id()))
                    .entity(createdSubmission)
                    .build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(e.getMessage())
                    .build();
        }
    }

    /**
     * Retrieves a submission by its ID.
     *
     * @param id the ID of the submission
     * @return a Response containing the SubmissionDTO if found, or 404 Not Found if not
     */
    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") Long id) {
        return submissionService.findSubmissionById(id)
                .map(SubmissionMapper::entityToSubmission)
                .map(Response::ok)
                .orElse(Response.status(Response.Status.NOT_FOUND))
                .build();
    }

    /**
     * Updates an existing submission.
     *
     * @param id         the ID of the submission to update
     * @param submission the SubmissionDTO containing updated data
     * @return a Response with the updated SubmissionDTO, or 404 Not Found if the submission does not exist
     */
    @PUT
    @Path("/{id}")
    @Transactional
    public Response update(@PathParam("id") Long id, SubmissionDTO submission) {
        var updatedEntity = submissionService.updateSubmission(id, submission);
        if (updatedEntity == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(SubmissionMapper.entityToSubmission(updatedEntity)).build();
    }

    /**
     * Deletes a submission by its ID.
     *
     * @param id the ID of the submission to delete
     * @return a Response with status 204 No Content if deleted, or 404 Not Found if not found
     */
    @DELETE
    @Path("/{id}")
    @Transactional
    public Response delete(@PathParam("id") Long id) {
        boolean deleted = submissionService.deleteSubmission(id);
        if (!deleted) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.noContent().build();
    }
}
