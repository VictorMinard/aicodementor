package fr.uge.aicodementor.service;

import com.fasterxml.jackson.core.json.JsonReadFeature;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import de.kherud.llama.InferenceParameters;
import de.kherud.llama.LlamaModel;
import de.kherud.llama.ModelParameters;
import fr.uge.aicodementor.DTO.LlmResultDTO;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Service class for interacting with a large language model (LLM).
 * This service manages the lifecycle of the LLM, including initialization and shutdown,
 * and provides methods for generating exercises, regenerating solutions, and regenerating unit tests.
 */
@ApplicationScoped
public class LLMService {

    static {
        // C'est l'équivalent exact de faire -Dde.kherud.llama.lib.path=...
        System.setProperty("de.kherud.llama.lib.path", "./llamaGpu");
    }
    /**
     * The Jackson ObjectMapper used to parse JSON output from the LLM.
     */
    @Inject
    ObjectMapper objectMapper;

    /**
     * The path to the LLM model file, configured via MicroProfile config.
     */
    @ConfigProperty(name = "aicodementor.llm.model.path", defaultValue = "llm/qwen2.5-coder-3b-instruct-q4_k_m.gguf")
    String modelPath;

    /**
     * The loaded LLM model instance.
     */
    private LlamaModel model;

    /**
     * Executor service used to run model generation tasks in virtual threads.
     */
    private final ExecutorService modelExecutor = Executors.newVirtualThreadPerTaskExecutor();

    /**
     * JSON grammar to strictly parse full exercise outputs.
     */
    private static final String JSON_GBNF_GRAMMAR =
            "root   ::= object\n" +
                    "value  ::= object | array | string | number | \"true\" | \"false\" | \"null\"\n" +
                    "object ::= \"{\" ws ( string \":\" ws value ( \",\" ws string \":\" ws value )* )? \"}\" ws\n" +
                    "array  ::= \"[\" ws ( value ( \",\" ws value )* )? \"]\" ws\n" +
                    "string ::= \"\\\"\" ( [^\"\\\\] | \"\\\\\" ( [\"\\\\/bfnrt] | \"u\" [0-9a-fA-F] [0-9a-fA-F] [0-9a-fA-F] [0-9a-fA-F] ) )* \"\\\"\" ws\n" +
                    "number ::= ( \"-\" )? ( [0-9] | [1-9] [0-9]* ) ( \".\" [0-9]+ )? ( [eE] [+-]? [0-9]+ )? ws\n" +
                    "ws     ::= ( [ \\t\\n] )*";

    /**
     * JSON grammar to parse only unit tests outputs.
     */
    private static final String JSON_TESTS_ONLY_GRAMMAR =
            "root ::= \"{\" ws \"\\\"unitTests\\\"\" \":\" ws string \"}\" ws\n" +
                    "string ::= \"\\\"\" ( [^\"\\\\] | \"\\\\\" ( [\"\\\\/bfnrt] | \"u\" [0-9a-fA-F] [0-9a-fA-F] [0-9a-fA-F] [0-9a-fA-F] ) )* \"\\\"\" ws\n" +
                    "ws ::= [ \\t\\n]*";

    /**
     * JSON grammar to parse only solution outputs.
     */
    private static final String JSON_SOLUTION_ONLY_GRAMMAR =
            "root ::= \"{\" ws \"\\\"solution\\\"\" \":\" ws string \"}\" ws\n" +
                    "string ::= \"\\\"\" ( [^\"\\\\] | \"\\\\\" ( [\"\\\\/bfnrt] | \"u\" [0-9a-fA-F] [0-9a-fA-F] [0-9a-fA-F] [0-9a-fA-F] ) )* \"\\\"\" ws\n" +
                    "ws ::= [ \\t\\n]*";

    /**
     * Initializes the LLM model after bean construction.
     * Configures model parameters including context size, GPU layers, parallelism, and thread batch size.
     * If the model file does not exist, initialization is skipped.
     */
    @PostConstruct
    void init() {
        int parallelUser = 4;
        File modelFile = new File(modelPath);
        if (!modelFile.exists()) {
            return;
        }
        try {
            ModelParameters params = new ModelParameters()
                    .setModel(modelPath)
                    .setCtxSize(parallelUser * 2048)
                    .setGpuLayers(99).setParallel(parallelUser)
                    .setThreadsBatch(Runtime.getRuntime().availableProcessors())
                    .setBatchSize(512);

            this.model = new LlamaModel(params);
            System.err.println("MODEL CHARGER AVEC SUCCES");
        } catch (Exception e) {
            System.err.println("ERREUR CRITIQUE LORS DU CHARGEMENT DE L'IA : " + e.getMessage());
        }
    }

    /**
     * Shuts down the LLM model and the executor service before bean destruction.
     */
    @PreDestroy
    void shutdown() {
        if (model != null) model.close();
        modelExecutor.shutdown();
    }

    /**
     * Generates a full exercise based on a user prompt.
     * @param userPrompt the textual description of the exercise
     * @return a LlmResultDTO with all exercise details
     * @throws IllegalStateException if the model is not loaded or generation fails
     */
    public LlmResultDTO generateExercise(String userPrompt) {
        try {
            return modelExecutor.submit(() -> internalGenerateExercise(userPrompt)).get();
        } catch (InterruptedException | ExecutionException e) {
            throw new IllegalStateException("Erreur lors de la génération", e);
        }
    }


    /**
     * Generates a complete exercise internally based on the user prompt.
     *
     * @param userPrompt the textual description of the exercise to generate
     * @return a LlmResultDTO containing the full exercise details
     * @throws IllegalStateException if the LLM model is not loaded
     */
    private LlmResultDTO internalGenerateExercise(String userPrompt) {
        if (this.model == null) throw new IllegalStateException("Le modèle LLM n'est pas chargé.");
        String finalPrompt = """
                <|system|>
                Tu es un expert Java pédagogique. Génère un exercice au format JSON strict.
                
                ### RÈGLES CRITIQUES
                1. **PAS D'IMPORTS** : Ne mets AUCUN `import` ni `package`. Ils sont ajoutés automatiquement.
                2. **STRUCTURE** : Génère une seule classe pour la solution et une seule classe pour les tests.
                3. **TESTS** : Fais au moins 5 méthodes de test distinctes.
                
                ### RÈGLES CRITIQUES DE LOGIQUE (POUR LES TESTS)
                1. **INTERDICTION DU VOID** : Les méthodes à tester NE DOIVENT PAS être `void` ni afficher dans la console (`System.out`).
                2. **RETOUR DE VALEUR** : Les méthodes doivent RETOURNER le résultat (String, int, List, boolean) pour pouvoir être testées via `assertEquals`.
                3. **Exemple** : Au lieu d'afficher "5 4 3", la méthode doit retourner la String "5 4 3".
                
                ### DÉTAILS DES CHAMPS
                - **codeSkeleton** : Signature + `// TODO` + `return` factice.
                - **unitTests** : Utiliser JUnit 5. **OBLIGATION** d'utiliser `assertEquals`, `assertTrue` ou `assertFalse`. Pas de commentaires de vérification.
                - **solution** : Implémentation complète retournant les valeurs.
                
                Format JSON attendu :
                {
                  "statement": "...",
                  "difficulty": "L1",
                  "concepts": ["..."],
                  "codeSkeleton": "class MaSolution { ... }",
                  "unitTests": "class MesTests { ... }",
                  "solution": "class MaSolution { ... }"
                }
                <|end|>
                <|user|>
                Sujet :""" + userPrompt + """
                <|end|>
                <|assistant|>
                """;
        return parseFullResult(callModel(finalPrompt, JSON_GBNF_GRAMMAR, 0.2f));
    }

    /**
     * Regenerates unit tests for a given solution code, replacing incorrect or incomplete tests.
     *
     * @param solutionCode the correct solution code
     * @param badTests the previous incorrect or incomplete unit tests
     * @return a string containing the corrected unit tests
     * @throws IllegalStateException if the model is not loaded or parsing fails
     */
    public String regenerateTests(String solutionCode, String badTests) {
        try {
            return modelExecutor.submit(() -> internalRegenerateTests(solutionCode, badTests)).get();
        } catch (InterruptedException | ExecutionException e) {
            throw new IllegalStateException("Erreur lors de la régénération", e);
        }
    }

    /**
     * Regenerates corrected unit tests internally based on a solution and previous bad tests.
     *
     * @param solutionCode the correct solution code
     * @param badTests the previous incorrect or incomplete unit tests
     * @return a string containing the corrected unit tests
     * @throws IllegalStateException if the LLM model is not loaded or parsing fails
     */
    private String internalRegenerateTests(String solutionCode, String badTests) {
        if (this.model == null) throw new IllegalStateException("Modèle non chargé.");
        String finalPrompt = """
                <|system|>
                Tu es un expert QA Java. Corrige les tests unitaires.
                Renvoie uniquement JSON : { "class MesTests { ... }" }
                
                RÈGLES :
                1. **PAS D'IMPORTS**.
                2. Appelle les méthodes testées DIRECTEMENT (sans `NomClasse.`).
                3. Utilise JUnit 5 (`@Test`, `assertEquals`, `assertThrows`).
                4. Fais au moins 5 méthodes de test distinctes.
                <|end|>
                <|user|>
                CODE SOLUTION :
                """ + solutionCode + """
                
                TESTS FAUX :
                """ + badTests + """
                
                Génère la classe de tests corrigée.
                <|end|>
                <|assistant|>
                """;
        String jsonString = callModel(finalPrompt, JSON_TESTS_ONLY_GRAMMAR, 0.5f);
        try {
            var reader = objectMapper.reader().with(JsonReadFeature.ALLOW_UNESCAPED_CONTROL_CHARS);
            JsonNode root = reader.readTree(jsonString);
            if (root.has("unitTests")) {
                return extractContent(root.get("unitTests"));
            }
            return "// Erreur de génération des tests";
        } catch (IOException e) {
            throw new IllegalStateException("Erreur parsing tests", e);
        }
    }

    /**
     * Regenerates a corrected solution internally based on a statement and code skeleton.
     *
     * @param statement the exercise statement
     * @param codeSkeleton the initial code skeleton
     * @return a string containing the fully implemented solution
     * @throws IllegalStateException if the LLM model is not loaded or parsing fails
     */
    public String regenerateSolution(String statement, String codeSkeleton) {
        try {
            return modelExecutor.submit(() -> internalRegenerateSolution(statement, codeSkeleton)).get();
        } catch (InterruptedException | ExecutionException e) {
            throw new IllegalStateException("Erreur régénération solution", e);
        }
    }

    private String internalRegenerateSolution(String statement, String codeSkeleton) {
        if (this.model == null) throw new IllegalStateException("Modèle non chargé.");
        String finalPrompt = """
                <|system|>
                Tu es un expert Java. Écris l'implémentation complète.
                Renvoie uniquement JSON : { "class MaSolution { ... }" }
                
                RÈGLES :
                1. **PAS D'IMPORTS**.
                2. Respecte la signature du squelette.
                3. Gère les cas limites (null, négatifs, etc.).
                4. **INTERDICTION DU VOID** : Les méthodes à tester NE DOIVENT PAS être `void` ni afficher dans la console (`System.out`).
                5. **RETOUR DE VALEUR** : Les méthodes doivent RETOURNER le résultat (String, int, List, boolean) pour pouvoir être testées via `assertEquals`.
                6. **Exemple** : Au lieu d'afficher "5 4 3", la méthode doit retourner la String "5 4 3".
                <|end|>
                <|user|>
                ÉNONCÉ :
                """ + statement + """
                
                SQUELETTE :
                """ + codeSkeleton + """
                
                Génère la solution.
                <|end|>
                <|assistant|>
                """;
        String jsonString = callModel(finalPrompt, JSON_SOLUTION_ONLY_GRAMMAR, 0.5f);
        try {
            var reader = objectMapper.reader().with(JsonReadFeature.ALLOW_UNESCAPED_CONTROL_CHARS);
            JsonNode root = reader.readTree(jsonString);
            if (root.has("solution")) {
                return extractContent(root.get("solution"));
            }
            return "// Erreur de génération";
        } catch (IOException e) {
            throw new IllegalStateException("Erreur parsing solution", e);
        }
    }

    /**
     * Calls the LLM model with a specific prompt, grammar, and temperature.
     *
     * @param prompt the text prompt to send to the model
     * @param grammar the grammar used to constrain model output
     * @param temp the temperature controlling randomness of output
     * @return the raw JSON output as a string
     */
    public String callModel(String prompt, String grammar, float temp) {
        InferenceParameters inferParams = new InferenceParameters(prompt)
                .setGrammar(grammar)
                .setTemperature(temp);
        StringBuilder rawJsonOutput = new StringBuilder();
        for (var output : model.generate(inferParams)) {
            rawJsonOutput.append(output.toString());
        }
        String res = rawJsonOutput.toString().trim();
        if (res.startsWith("```json")) res = res.substring(7);
        if (res.startsWith("```")) res = res.substring(3);
        if (res.endsWith("```")) res = res.substring(0, res.length() - 3);
        return res;
    }

    /**
     * Parses a full JSON result from the model into a LlmResultDTO.
     *
     * @param jsonString the JSON string returned by the model
     * @return a LlmResultDTO containing statement, difficulty, concepts, code skeleton, unit tests, and solution
     * @throws IllegalStateException if parsing fails
     */
    private LlmResultDTO parseFullResult(String jsonString) {
        try {
            var reader = objectMapper.reader().with(JsonReadFeature.ALLOW_UNESCAPED_CONTROL_CHARS);
            JsonNode root = reader.readTree(jsonString);
            if (root.has("exercice")) root = root.get("exercice");
            else if (root.has("exercise")) root = root.get("exercise");
            String statement = extractString(root, "statement", "titre", "enonce");
            String difficulty = extractString(root, "difficulty", "niveau");
            List<String> concepts = Collections.emptyList();
            if (root.has("concepts"))
                concepts = objectMapper.convertValue(root.get("concepts"), new TypeReference<List<String>>() {
                });
            String codeSkeleton = extractContent(root.get("codeSkeleton"));
            String solution = extractContent(root.get("solution"));
            String unitTests = extractContent(root.get("unitTests"));
            return new LlmResultDTO(statement, difficulty, concepts, codeSkeleton, unitTests, solution);
        } catch (IOException e) {
            throw new IllegalStateException("Erreur parsing complet", e);
        }
    }

    /**
     * Extracts the value of the first existing key from a JSON node.
     *
     * @param root the JSON node
     * @param keys the possible keys to extract
     * @return the value of the first key found, or empty string if none exist
     */
    private String extractString(JsonNode root, String... keys) {
        for (String key : keys) if (root.has(key)) return root.get(key).asText();
        return "";
    }

    /**
     * Extracts the textual content from a JSON node.
     *
     * @param node the JSON node
     * @return the extracted text, or an empty string if the node is null
     */
    private String extractContent(JsonNode node) {
        if (node == null || node.isNull()) return "";
        if (node.isTextual()) return node.asText();
        if (node.isArray()) {
            StringBuilder sb = new StringBuilder();
            for (JsonNode n : node) {
                sb.append(n.has("code") ? n.get("code").asText() : n.asText()).append("\n");
            }
            return sb.toString();
        }
        if (node.isObject() && node.has("code")) return node.get("code").asText();
        return node.toString();
    }
}