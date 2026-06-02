/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package civix.election.presentation.web.exception;

import civix.core.exception.BusinessException;
import civix.core.model.dto.ApiResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 *
 * @author A1047782
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private final ObjectMapper objectMapper = new ObjectMapper();

    // Validation DTO
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<List<String>>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        List<String> errors = new ArrayList<>();

        // Erreurs sur les champs (@NotNull, @NotBlank, etc.)
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errors.add(error.getDefaultMessage() + " (" + error.getRejectedValue() + ")");
        }

        // Erreurs globales (ex : @ValidDateRange sur le DTO)
        ex.getBindingResult().getGlobalErrors().forEach(error -> errors.add(error.getDefaultMessage()));

        return new ResponseEntity<>(ApiResponse.error("Une erreur est survenue lors de la validation de la payload.", "VALIDATION_ERROR", errors), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(feign.FeignException.class)
    public ResponseEntity<ApiResponse<?>> handleFeignException(feign.FeignException ex) {

        try {
            String responseBody = ex.contentUTF8();
            if (responseBody != null && !responseBody.isEmpty()) {
                ApiResponse<?> apiResponse
                        = objectMapper.readValue(responseBody, ApiResponse.class);
                return ResponseEntity
                        .status(ex.status())
                        .body(apiResponse);
            }

        } catch (Exception e) {
            e.printStackTrace();
            // fallback si parsing échoue
        }
        return ResponseEntity.status(500).body(ApiResponse.error("Erreur interne while parsing FRep"));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<?>> test(HttpMessageNotReadableException ex) {
        // Récupère la cause la plus spécifique
        Throwable rootCause = org.springframework.core.NestedExceptionUtils.getMostSpecificCause(ex);

        if (rootCause instanceof com.fasterxml.jackson.databind.exc.InvalidFormatException) {

            com.fasterxml.jackson.databind.exc.InvalidFormatException ife
                    = (com.fasterxml.jackson.databind.exc.InvalidFormatException) rootCause;

            Object invalidValue = ife.getValue();

            String fieldName = "unknown";
            if (!ife.getPath().isEmpty()) {
                fieldName = ife.getPath().get(0).getFieldName();
            }

            if (ife.getTargetType().equals(Date.class)) {

                return ResponseEntity.badRequest().body(
                        ApiResponse.error(
                                "INVALID_DATE_FORMAT",
                                "La valeur '" + invalidValue
                                + "' n'est pas une date valide pour le champ '"
                                + fieldName
                        )
                );
            }
        }

        // fallback générique
        return ResponseEntity.badRequest().body(
                ApiResponse.error(
                        "MALFORMED_JSON",
                        "Requête JSON invalide."
                )
        );
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusinessException(BusinessException ex) {
        return new ResponseEntity<>(
                ApiResponse.error(ex.getMessage(), ex.getCode()),
                HttpStatus.valueOf(ex.getCodeValue())
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<?>> handleDataIntegrity(DataIntegrityViolationException ex) {

        Throwable cause = ex.getCause();

        if (cause instanceof ConstraintViolationException) {
            return ResponseEntity
                    .badRequest()
                    .body(ApiResponse.error("Violation de contrainte (clé étrangère invalide)."));
        }

        return ResponseEntity
                .internalServerError()
                .body(ApiResponse.error("Erreur base de données."));
    }

    // Toutes les autres exceptions
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<?>> handleAllExceptions(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error(ex.getMessage()));
    }

}
