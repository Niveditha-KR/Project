package com.cts.medichain.exception;
 
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
 
import java.time.LocalDateTime;
import java.util.stream.Collectors;
 
@RestControllerAdvice
public class GlobalExceptionHandler {
	
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponse> handleValidationErrors(
	        MethodArgumentNotValidException ex,
	        WebRequest request) {

	    String message = ex.getBindingResult()
	            .getFieldErrors()
	            .stream()
	            .map(err -> err.getField() + ": " + err.getDefaultMessage())
	            .collect(Collectors.joining(", "));

	    return buildResponse(
	            HttpStatus.BAD_REQUEST,
	            "VALIDATION_ERROR",
	            message,
	            request
	    );
	}
	
	@ExceptionHandler(InvalidRequestException.class)
	public ResponseEntity<ErrorResponse> handleInvalidRequest(
	        InvalidRequestException ex,
	        WebRequest request) {

	    String path = request.getDescription(false);

	    // ✅ Special handling only for login endpoint
	    if (path.contains("/api/prelogin/login")) {
	        return buildResponse(
	                HttpStatus.UNAUTHORIZED,
	                "AUTHENTICATION_FAILED",
	                ex.getMessage(),
	                request
	        );
	    }

	    // ✅ Default behavior (unchanged for all other modules)
	    return buildResponse(
	            HttpStatus.BAD_REQUEST,
	            "INVALID_REQUEST",
	            ex.getMessage(),
	            request
	    );
	}
	
	@ExceptionHandler(RuntimeException.class)
	public ResponseEntity<ErrorResponse> handleRuntimeExceptions(
	        RuntimeException ex,
	        WebRequest request) {

	    return buildResponse(
	            HttpStatus.BAD_REQUEST,
	            "INVALID_REQUEST",
	            ex.getMessage(),
	            request
	    );
	}
 
    // 2. Existing: Resource Not Found
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex, WebRequest request) {
        return buildResponse(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", ex.getMessage(), request);
    }
 
    // 3. NEW: Handle Malformed JSON (Edge Case: Teammate sends a String where a Double should be)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleMalformedJson(HttpMessageNotReadableException ex, WebRequest request) {
        return buildResponse(HttpStatus.BAD_REQUEST, "MALFORMED_JSON", 
            "The request body contains invalid data types or formatting errors.", request);
    }
 
    // 4. NEW: Handle Path Variable Mismatches (Edge Case: Calling /api/invoices/abc instead of /api/invoices/123)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex, WebRequest request) {
        String message = String.format("Parameter '%s' should be of type %s", ex.getName(), ex.getRequiredType().getSimpleName());
        return buildResponse(HttpStatus.BAD_REQUEST, "TYPE_MISMATCH", message, request);
    }
 
    // 5. NEW: Handle Database Constraint Violations (Edge Case: Unique constraint or Foreign Key failure)
    @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDatabaseConstraints(Exception ex, WebRequest request) {
        return buildResponse(HttpStatus.CONFLICT, "DATABASE_ERROR", 
            "Database constraint violation. Check for duplicate names or invalid IDs.", request);
    }
 
    // 6. Existing: Security / Access Denied
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex, WebRequest request) {
        return buildResponse(HttpStatus.FORBIDDEN, "ACCESS_DENIED", 
            "You do not have the required permissions for this action.", request);
    }
 
    // 7. Existing: Global Catch-all
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGlobalException(Exception ex, WebRequest request) {
        // Log the actual exception for debugging
        ex.printStackTrace(); 
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "SERVER_ERROR", 
            "An unexpected internal error occurred.", request);
    }
 
    private ResponseEntity<ErrorResponse> buildResponse(HttpStatus status, String errorType, String message, WebRequest request) {
        ErrorResponse error = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(status.value())
                .error(errorType)
                .message(message)
                .path(request.getDescription(false).replace("uri=", ""))
                .build();
        return new ResponseEntity<>(error, status);
    }
    
    
}