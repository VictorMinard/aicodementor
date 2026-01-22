package fr.uge.aicodementor.restService;

import fr.uge.aicodementor.DTO.TipsDTO;
import fr.uge.aicodementor.service.LLMService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

/**
 * REST resource for generating hints (tips) for students using an LLM.
 * Receives the student's code, statement, and errors, and returns
 * a short, encouraging hint without giving the solution.
 */
@Path("/llm")
@Produces(MediaType.TEXT_PLAIN)
@Consumes(MediaType.APPLICATION_JSON)
public class Tips {

  @Inject
  LLMService llmService;

  /**
   * Generates a short hint for a student based on the provided statement,
   * code, and compilation or runtime errors.
   * <p>
   * The hint is designed to help the student without giving away the solution,
   * in French and limited to two sentences.
   * </p>
   *
   * @param request a TipsDTO containing the exercise statement, student's code, and errors
   * @return a short hint as a plain text string
   */
  @POST
  @Path("/tips")
  public String generateTips(TipsDTO request) {
    String prompt = """
                <|system|>
                Tu es un mentor expert en Java. Ton but est de débloquer l'étudiant sans lui donner la réponse.
                Réponds en français, en 2 phrases maximum. Sois encourageant.
                <|end|>
                <|user|>
                Voici l'énoncé :""" + request.statement() + """
                
                Voici mon code :
                """ + request.code() + """
                
                Voici l'erreur obtenue :
                """ + request.errors() + """
                
                Donne-moi un indice court sur la cause de l'erreur (sans écrire de code).
                <|end|>
                <|assistant|>
                """;

    String temp = llmService.callModel(prompt, null, 0.5f);
    return temp.replace("|<end|>", "")
            .replace("<|end|>", "")
            .replace("<|im_end|>", "")
            .trim();
  }
}
