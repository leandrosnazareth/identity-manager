package com.leandrosnazareth.identity_manager.exception;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ApiError {
	Instant timestamp;
	HttpStatus status;
	String message;
	String path;
	List<String> errors;
}
