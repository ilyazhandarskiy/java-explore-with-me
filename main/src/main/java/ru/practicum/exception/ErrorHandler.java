package ru.practicum.exception;

import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.stream.Collectors;

@RestControllerAdvice
public class ErrorHandler {

    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final String NOT_FOUND_REASON = "The required object was not found.";
    private static final String CONFLICT_REASON = "Integrity constraint has been violated.";
    private static final String BAD_REQUEST_REASON = "Incorrectly made request.";
    private static final String FORBIDDEN_REASON = "Access is denied.";
    public static final String INTERNAL_SERVER_ERROR_REASON = "Internal server error.";

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiError handleNotFound(final Exception e) {
        return createResponse(HttpStatus.NOT_FOUND, NOT_FOUND_REASON, e.getMessage());
    }

    @ExceptionHandler(ForbiddenException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ApiError forbidden(final Exception e) {
        return createResponse(HttpStatus.FORBIDDEN, FORBIDDEN_REASON, e.getMessage());
    }

    @ExceptionHandler({DataIntegrityViolationException.class, ConflictException.class,
            PessimisticLockingFailureException.class})
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiError conflict(final Exception e) {
        return createResponse(HttpStatus.CONFLICT, CONFLICT_REASON, e.getMessage());
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiError optimisticLockConflict() {
        return createResponse(HttpStatus.CONFLICT, CONFLICT_REASON,
                "The resource was modified or deleted by another request. Reload it and try again.");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleValidation(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getAllErrors().stream()
                .map(this::formatValidationError)
                .sorted()
                .collect(Collectors.joining(", "));
        return createResponse(HttpStatus.BAD_REQUEST, BAD_REQUEST_REASON, message);
    }

    private String formatValidationError(ObjectError error) {
        String message = Objects.requireNonNullElse(error.getDefaultMessage(), "Invalid value");
        return error instanceof FieldError fieldError ? fieldError.getField() + ": " + message : message;
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler({MissingRequestHeaderException.class, ConstraintViolationException.class,
            MissingServletRequestParameterException.class,
            MethodArgumentTypeMismatchException.class, HttpMessageNotReadableException.class,
            BadRequestException.class})
    public ApiError badRequest(final Exception e) {
        return createResponse(HttpStatus.BAD_REQUEST, BAD_REQUEST_REASON, e.getMessage());
    }

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler
    public ApiError internalServerError(final Exception e) {
        return createResponse(HttpStatus.INTERNAL_SERVER_ERROR, INTERNAL_SERVER_ERROR_REASON, e.getMessage());
    }

    private ApiError createResponse(HttpStatus status, String reason, String message) {
        return ApiError.builder()
                .status(status.value() + " " + status.name())
                .reason(reason)
                .message(message)
                .timestamp(LocalDateTime.now().format(TIMESTAMP_FORMAT))
                .build();
    }
}
