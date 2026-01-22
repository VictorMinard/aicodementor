package fr.uge.aicodementor.restService;

import fr.uge.aicodementor.DTO.ExecutionResultDTO;
import fr.uge.aicodementor.service.CodeExecutorService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * REST resource for executing code and running tests.
 * Provides an endpoint to submit code and unit tests, which will be compiled and executed
 * using the CodeExecutorService.
 */
@Path("/execute")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ExecuteResource {

  @Inject
  CodeExecutorService executorService;

  /**
   * Request body for executing code.
   *
   * @param solution the solution code submitted by the client
   * @param tests    the unit tests to run against the solution
   */
  public record ExecuteRequest(String solution, String tests) {}

  /**
   * Executes the submitted solution with the provided tests.
   *
   * @param request the execution request containing solution and tests; must not be null
   * @return a Response containing the ExecutionResultDTO in JSON format,
   *         or a 400 Bad Request if solution or tests are missing
   */
  @POST
  @Path("/tests")
  public Response executeTests(ExecuteRequest request) {
    if (request.solution == null || request.tests == null) {
      return Response.status(Response.Status.BAD_REQUEST).build();
    }

    ExecutionResultDTO result = executorService.compileAndRunTests(request.solution, request.tests);
    return Response.ok(result).build();
  }
}
