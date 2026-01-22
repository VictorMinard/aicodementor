package fr.uge.aicodementor.restService;

import fr.uge.aicodementor.DTO.LlmResultDTO;
import fr.uge.aicodementor.DTO.PromptDTO;
import fr.uge.aicodementor.service.LLMService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

/**
 * REST resource for interacting with the Large Language Model (LLM) service.
 * <p>
 * Provides endpoints to generate exercises, regenerate tests, and regenerate solutions.
 * </p>
 */
@Path("/llm")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class LLMResource {

  @Inject
  LLMService llmService;

  /**
   * Generates a new exercise based on the provided prompt.
   *
   * @param prompt the PromptDTO containing the text prompt; must not be null or empty
   * @return a Response containing the generated LlmResultDTO, or 400 Bad Request if the prompt is invalid
   */
  @POST
  @Path("/generate")
  public Response generate(PromptDTO prompt) {
    if (prompt.text() == null || prompt.text().isBlank()) {
      return Response.status(Response.Status.BAD_REQUEST).entity("Le prompt est vide").build();
    }
    var result = llmService.generateExercise(prompt.text());
    return Response.ok(result).build();
  }

  /**
   * Request body for regenerating tests.
   *
   * @param solution the solution code
   * @param tests    the existing tests
   */
  public record RegenerateRequest(String solution, String tests) {}

  /**
   * Regenerates unit tests for a given solution.
   *
   * @param request the RegenerateRequest containing the solution and current tests; must not be null
   * @return a Response containing the new LlmResultDTO with updated tests, or 400/500 on error
   */
  @POST
  @Path("/regenerate-tests")
  public Response regenerateTests(RegenerateRequest request) {
    if (request.solution() == null || request.tests() == null) {
      return Response.status(Response.Status.BAD_REQUEST)
              .entity("Solution et Tests actuels sont requis.").build();
    }
    try {
      String newTests = llmService.regenerateTests(request.solution(), request.tests());
      return Response.ok(new LlmResultDTO(null, null, List.of(), null, newTests, null)).build();
    } catch (Exception e) {
      return Response.serverError().entity(e.getMessage()).build();
    }
  }

  /**
   * Request body for regenerating a solution.
   *
   * @param statement    the exercise statement
   * @param codeSkeleton the skeleton code of the exercise
   */
  public record RegenerateSolutionRequest(String statement, String codeSkeleton) {}

  /**
   * Regenerates the solution for a given exercise statement and code skeleton.
   *
   * @param request the RegenerateSolutionRequest containing statement and skeleton; must not be null
   * @return a Response containing the new LlmResultDTO with updated solution, or 400/500 on error
   */
  @POST
  @Path("/regenerate-solution")
  public Response regenerateSolution(RegenerateSolutionRequest request) {
    if (request.statement() == null || request.codeSkeleton() == null) {
      return Response.status(Response.Status.BAD_REQUEST).entity("Données manquantes").build();
    }
    try {
      String newSolution = llmService.regenerateSolution(request.statement(), request.codeSkeleton());
      return Response.ok(new LlmResultDTO(null, null, List.of(), null, null, newSolution)).build();
    } catch (Exception e) {
      return Response.serverError().entity(e.getMessage()).build();
    }
  }
}
