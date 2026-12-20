package ir.sashia.games.central.shared.api.internal;

import ir.sashia.games.central.shared.api.ApiException;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.MessageSource;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Slf4j
@RestControllerAdvice
class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    private final MessageSource messages;

    ApiExceptionHandler(@Qualifier("messageSource") MessageSource messages) {
        this.messages = messages;
    }

    @ExceptionHandler(ApiException.class)
    ResponseEntity<Object> expected(ApiException ex, Locale locale) {
        return problem(ex.status(), new HttpHeaders(), ex.getMessage(), locale, List.of());
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<Object> unexpected(Exception ex, WebRequest request) throws Exception {
        if (ex instanceof AccessDeniedException || ex instanceof AuthenticationException
                || AnnotatedElementUtils.hasAnnotation(ex.getClass(), ResponseStatus.class)) {
            throw ex;
        }
        return handleExceptionInternal(ex, null, new HttpHeaders(), HttpStatus.INTERNAL_SERVER_ERROR, request);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(@NonNull Exception ex, Object body, @NonNull HttpHeaders headers,
                                                             @NonNull HttpStatusCode status, @NonNull WebRequest request) {
        if (request instanceof NativeWebRequest nativeRequest) {
            var response = nativeRequest.getNativeResponse(HttpServletResponse.class);
            if (response != null && response.isCommitted()) {
                return null;
            }
        }

        Locale locale = LocaleContextHolder.getLocale();
        List<Violation> violations = new ArrayList<>();
        String code = switch (status.value()) {
            case 400 -> "INVALID_REQUEST";
            case 404 -> "NOT_FOUND";
            case 405 -> "METHOD_NOT_ALLOWED";
            case 415 -> "UNSUPPORTED_MEDIA_TYPE";
            default -> "HTTP_" + status.value();
        };

        if (status.is5xxServerError()) {
            log.error("MVC request failed with status {}", status.value(), ex);
            code = "INTERNAL_ERROR";
        } else if (ex instanceof MethodArgumentNotValidException invalid) {
            code = "VALIDATION_FAILED";
            invalid.getBindingResult().getAllErrors().forEach(error ->
                    violations.add(violation(error, "body", locale)));
        } else if (ex instanceof HandlerMethodValidationException invalid) {
            code = "VALIDATION_FAILED";
            for (var result : invalid.getParameterValidationResults()) {
                var name = result.getMethodParameter().getParameterName();
                for (var error : result.getResolvableErrors()) {
                    violations.add(violation(error, name == null ? "parameter" : name, locale));
                }
            }
        } else if (ex instanceof HttpMessageNotReadableException) {
            code = "UNREADABLE_BODY";
        }
        return problem(status, headers, code, locale, violations);
    }

    private ResponseEntity<Object> problem(HttpStatusCode status, HttpHeaders headers, String code,
                                           Locale locale, List<Violation> violations) {
        String fallback = messages.getMessage("api.REQUEST_FAILED", null, locale);
        var detail = messages.getMessage("api." + code, null, fallback, locale);
        var problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setProperty("code", code);
        if (!violations.isEmpty()) {
            problem.setProperty("errors", violations);
        }
        return new ResponseEntity<>(problem, headers, status);
    }

    private Violation violation(MessageSourceResolvable error, String fallbackField, Locale locale) {
        String field = error instanceof FieldError fe ? fe.getField() : fallbackField;
        String[] codes = error.getCodes();
        String constraint = codes == null || codes.length == 0 ? "" : codes[codes.length - 1];
        String code = switch (constraint) {
            case "NotNull", "NotEmpty", "NotBlank" -> "REQUIRED";
            case "Size", "Length" -> "INVALID_SIZE";
            case "Min", "Max", "Positive", "PositiveOrZero", "DecimalMin", "DecimalMax" -> "OUT_OF_RANGE";
            default -> "INVALID_VALUE";
        };
        return new Violation(field, code, messages.getMessage("validation." + code, null, locale));
    }

    private record Violation(String field, String code, String message) {}
}
