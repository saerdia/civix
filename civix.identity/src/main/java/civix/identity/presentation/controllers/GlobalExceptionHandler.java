/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package civix.identity.presentation.controllers;

import civix.core.exception.BusinessException;
import civix.core.exception.ImportValidationException;
import civix.core.model.dto.ApiResponse;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import java.util.HashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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

    // Validation DTO
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        StringBuilder sb = new StringBuilder();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            sb.append(error.getField())
                    .append(": ")
                    .append(error.getDefaultMessage())
                    .append("; ");
        }
        String message = sb.toString();
        return new ResponseEntity<>(ApiResponse.error(message, "VALIDATION_ERROR"), HttpStatus.BAD_REQUEST);
    }

     @ExceptionHandler(InvalidFormatException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidFormatException(InvalidFormatException ex) {
        String fieldName = ex.getPath().get(0).getFieldName();
        String value = ex.getValue() != null ? ex.getValue().toString() : "null";
        String msg = "Valeur invalide pour le champ '" + fieldName + "': '" + value + "'";

        Map<String, Object> body = new HashMap<>();
        body.put("success", false);
        body.put("message", msg);

        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }
    
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusinessException(BusinessException ex) {
        return new ResponseEntity<>(
                ApiResponse.error(ex.getMessage(), ex.getCode()),
                HttpStatus.valueOf(ex.getCodeValue())
        );
    }

    @ExceptionHandler(ImportValidationException.class)
    public ResponseEntity<ApiResponse<?>> handleBusinessException(ImportValidationException ex) {
        return new ResponseEntity<>(
                ApiResponse.error(ex.getMessage(), "VALIDATION_ERROR", ex.getErrors()),
                HttpStatus.BAD_REQUEST);
    }

    // Toutes les autres exceptions
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<?>> handleAllExceptions(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error(ex.getMessage()));
    }

}