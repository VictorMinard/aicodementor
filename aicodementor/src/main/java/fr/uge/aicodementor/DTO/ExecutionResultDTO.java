package fr.uge.aicodementor.DTO;

import java.util.List;

/**
 * Data Transfer Object (DTO) representing the result of a program execution.
 *
 * @param success true if the execution completed without errors
 * @param output  the standard output of the program (what it printed to System.out)
 * @param errors  a list of compilation or testing errors (immutable)
 */
public record ExecutionResultDTO(
        boolean success,
        String output,
        List<String> errors
) {
    /**
     * Compact constructor to ensure the list of errors is immutable.
     *
     * @param success whether the execution succeeded
     * @param output  the standard output of the program
     * @param errors  the list of compilation or testing errors
     */
    public ExecutionResultDTO {
        errors = List.copyOf(errors);
    }
}
