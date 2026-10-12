package com.example.seathold.util;

import com.example.seathold.dto.ErrorResponseDto;
import org.springframework.validation.BindingResult;
import jakarta.validation.ConstraintViolation;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class ValidationErrorBuilder {

    public static ErrorResponseDto buildFieldErrors(BindingResult bindingResult) {
        List<ErrorResponseDto.FieldError> fieldErrors = bindingResult
            .getFieldErrors()
            .stream()
            .map(error -> new ErrorResponseDto.FieldError(
                error.getField(),
                error.getRejectedValue(),
                error.getDefaultMessage()
            ))
            .collect(Collectors.toList());

        ErrorResponseDto response = new ErrorResponseDto();
        response.setError("validation_failed");
        response.setMessage(
            String.format("Validation failed for %d field(s)",
            fieldErrors.size())
        );
        response.setFieldErrors(fieldErrors);
        response.setTimestamp(LocalDateTime.now());

        return response;
    }

    public static ErrorResponseDto buildConstraintViolations(Set<ConstraintViolation<?>> violations) {
        List<ErrorResponseDto.FieldError> fieldErrors = violations
            .stream()
            .map(violation -> new ErrorResponseDto.FieldError(
                violation.getPropertyPath().toString(),
                violation.getInvalidValue(),
                violation.getMessage()
            ))
            .collect(Collectors.toList());

        ErrorResponseDto response = new ErrorResponseDto();
        response.setError("validation_failed");
        response.setMessage(
            String.format("Validation failed for %d field(s)",
            fieldErrors.size())
        );
        response.setFieldErrors(fieldErrors);
        response.setTimestamp(LocalDateTime.now());

        return response;
    }
}
