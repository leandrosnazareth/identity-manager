package com.leandrosnazareth.identity_manager.exception;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

import jakarta.validation.ConstraintViolationException;

@ControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ApiError> handleNotFound(ResourceNotFoundException ex, WebRequest request) {
		return buildError(HttpStatus.NOT_FOUND, ex, request, null);
	}

	@ExceptionHandler({ BusinessException.class, IllegalArgumentException.class })
	public ResponseEntity<ApiError> handleBusiness(RuntimeException ex, WebRequest request) {
		return buildError(HttpStatus.BAD_REQUEST, ex, request, null);
	}

	@ExceptionHandler({ UnauthorizedException.class, InvalidTokenException.class })
	public ResponseEntity<ApiError> handleUnauthorized(RuntimeException ex, WebRequest request) {
		return buildError(HttpStatus.UNAUTHORIZED, ex, request, null);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex, WebRequest request) {
		List<String> errors = ex.getBindingResult().getFieldErrors().stream()
			.map(fieldError -> fieldError.getField() + ": " + fieldError.getDefaultMessage())
			.toList();
		return buildError(HttpStatus.BAD_REQUEST, ex, request, errors);
	}

	@ExceptionHandler(ConstraintViolationException.class)
	public ResponseEntity<ApiError> handleConstraint(ConstraintViolationException ex, WebRequest request) {
		List<String> errors = ex.getConstraintViolations().stream()
			.map(v -> v.getPropertyPath() + ": " + v.getMessage())
			.collect(Collectors.toList());
		return buildError(HttpStatus.BAD_REQUEST, ex, request, errors);
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiError> handleDefault(Exception ex, WebRequest request) {
		return buildError(HttpStatus.INTERNAL_SERVER_ERROR, ex, request, null);
	}

	private ResponseEntity<ApiError> buildError(HttpStatus status, Exception ex, WebRequest request, List<String> errors) {
		ApiError apiError = ApiError.builder()
			.status(status)
			.message(ex.getMessage())
			.path(request.getDescription(false).replace("uri=", ""))
			.errors(errors == null ? Collections.emptyList() : errors)
			.timestamp(java.time.Instant.now())
			.build();
		return ResponseEntity.status(status).body(apiError);
	}
}
