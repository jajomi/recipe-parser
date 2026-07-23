package dev.jasonmiller.recipe_parser.exception;

import dev.jasonmiller.recipe_parser.dto.ErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(FetchException.class)
    public ResponseEntity<ErrorResponse> handleFetchException(FetchException e) {
        logger.warn("Fetch failed for {}: {}", e.getSourceUrl(), e.getMessage());
        ErrorResponse error = new ErrorResponse(e.getSourceUrl(), "FETCH_FAILED", e.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(error);
    }

    @ExceptionHandler(NoRecipeFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoRecipeFound(NoRecipeFoundException e) {
        logger.warn("No recipe found at {}", e.getSourceUrl());
        ErrorResponse error = new ErrorResponse(e.getSourceUrl(), "NO_RECIPE_FOUND", e.getMessage());
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .reduce((a, b) -> a + "; " + b)
                .orElse("Validation failed");
        ErrorResponse error = new ErrorResponse(null, "INVALID_REQUEST", message);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
}
