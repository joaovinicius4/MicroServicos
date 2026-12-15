package com.bancoj.banking.dto;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;

public record ApiErrorResponse(
		int status,
		String error,
		String message,
		Instant timestamp,
		List<FieldErrorDetail> fieldErrors
) {
	public record FieldErrorDetail(String field, String message) {
	}

	public static ApiErrorResponse of(HttpStatus status, String message) {
		return new ApiErrorResponse(
				status.value(),
				status.getReasonPhrase(),
				message,
				Instant.now(),
				List.of()
		);
	}

	public static ApiErrorResponse ofValidation(String message, List<FieldErrorDetail> fieldErrors) {
		return new ApiErrorResponse(
				HttpStatus.BAD_REQUEST.value(),
				HttpStatus.BAD_REQUEST.getReasonPhrase(),
				message,
				Instant.now(),
				fieldErrors
		);
	}
}
