package uy.com.meimporta.restaurant.exception;

import jakarta.annotation.Nullable;
import jakarta.servlet.http.HttpServletRequest;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageConversionException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.ErrorResponseException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.springframework.core.annotation.AnnotatedElementUtils.findMergedAnnotation;

@Slf4j
@ControllerAdvice
@NoArgsConstructor
public class ExceptionTranslator extends ResponseEntityExceptionHandler {

  private static final String FIELD_ERRORS_KEY = "fieldErrors";
  private static final String MESSAGE_KEY = "message";
  private static final String PATH_KEY = "path";

  @ExceptionHandler
  public ResponseEntity<Object> handleAnyException(Throwable ex, NativeWebRequest request) {
    log.error("Exception with message: {}", ex.getMessage());
    ProblemDetail pdCause = wrapAndCustomizeProblem(ex, request);
    return handleExceptionInternal(
        (Exception) ex,
        pdCause,
        buildHeaders(ex),
        HttpStatusCode.valueOf(pdCause.getStatus()),
        request);
  }

  @Nullable
  @Override
  protected ResponseEntity<Object> handleExceptionInternal(
      Exception ex,
      @Nullable Object body,
      HttpHeaders headers,
      HttpStatusCode statusCode,
      WebRequest request) {
    body = body == null ? wrapAndCustomizeProblem(ex, (NativeWebRequest) request) : body;
    return super.handleExceptionInternal(ex, body, headers, statusCode, request);
  }

  protected ProblemDetail wrapAndCustomizeProblem(Throwable ex, NativeWebRequest request) {
    return customizeProblem(getProblemDetailWithCause(ex), ex, request);
  }

  private ProblemDetail getProblemDetailWithCause(Throwable ex) {
    if (ex instanceof ErrorResponseException exp) {
      return exp.getBody();
    }
    return ProblemDetail.forStatus(toStatus(ex).value());
  }

  protected ProblemDetail customizeProblem(
      ProblemDetail problem, Throwable err, NativeWebRequest request) {
    if (problem.getStatus() <= 0) {
      problem.setStatus(toStatus(err));
    }
    String title = extractTitle(err, problem.getStatus());
    if (problem.getTitle() == null || !problem.getTitle().equals(title)) {
      problem.setTitle(title);
    }
    if (problem.getDetail() == null) {
      problem.setDetail(getCustomizedErrorDetails(err));
    }

    if (problem.getProperties() == null || !problem.getProperties().containsKey(MESSAGE_KEY)) {
      problem.setProperty(
          MESSAGE_KEY,
          getMappedMessageKey(err) != null
              ? getMappedMessageKey(err)
              : "error.http." + problem.getStatus());
    }
    if (problem.getProperties() == null || !problem.getProperties().containsKey(PATH_KEY)) {
      problem.setProperty(PATH_KEY, getPathValue(request));
    }
    if ((err instanceof MethodArgumentNotValidException)
        && (problem.getProperties() == null
            || !problem.getProperties().containsKey(FIELD_ERRORS_KEY))) {
      problem.setProperty(FIELD_ERRORS_KEY, getFieldErrors((MethodArgumentNotValidException) err));
    }
    return problem;
  }

  private String extractTitle(Throwable err, int statusCode) {
    return getCustomizedTitle(err) != null
        ? getCustomizedTitle(err)
        : extractTitleForResponseStatus(err, statusCode);
  }

  private List<FieldErrorVM> getFieldErrors(MethodArgumentNotValidException ex) {
    return ex.getBindingResult().getFieldErrors().stream()
        .map(
            f ->
                new FieldErrorVM(
                    f.getObjectName().replaceFirst("<%= dtoSuffix %>$", ""),
                    f.getField(),
                    StringUtils.isNotBlank(f.getDefaultMessage())
                        ? f.getDefaultMessage()
                        : f.getCode()))
        .collect(Collectors.toList());
  }

  private String extractTitleForResponseStatus(Throwable err, int statusCode) {
    ResponseStatus specialStatus = extractResponseStatus(err);
    return specialStatus == null
        ? HttpStatus.valueOf(statusCode).getReasonPhrase()
        : specialStatus.reason();
  }

  private HttpStatus toStatus(final Throwable throwable) {
    if (throwable instanceof ErrorResponse err) {
      return HttpStatus.valueOf(err.getBody().getStatus());
    }
    return Optional.ofNullable(getMappedStatus(throwable))
        .orElse(
            Optional.ofNullable(resolveResponseStatus(throwable))
                .map(ResponseStatus::value)
                .orElse(HttpStatus.INTERNAL_SERVER_ERROR));
  }

  private ResponseStatus extractResponseStatus(final Throwable throwable) {
    return Optional.ofNullable(resolveResponseStatus(throwable)).orElse(null);
  }

  private ResponseStatus resolveResponseStatus(final Throwable type) {
    final ResponseStatus candidate = findMergedAnnotation(type.getClass(), ResponseStatus.class);
    return candidate == null && type.getCause() != null
        ? resolveResponseStatus(type.getCause())
        : candidate;
  }

  private String getMappedMessageKey(Throwable err) {
    if (err instanceof MethodArgumentNotValidException) {
      return "error.validation";
    }
    return null;
  }

  private String getCustomizedTitle(Throwable err) {
    if (err instanceof MethodArgumentNotValidException) {
      return "Method argument not valid";
    }
    return null;
  }

  private String getCustomizedErrorDetails(Throwable err) {
    if (err instanceof HttpMessageConversionException) {
      return "Unable to convert http message";
    }
    if (containsPackageName(err.getMessage())) {
      return "Unexpected runtime exception";
    }
    return err.getCause() != null ? err.getCause().getMessage() : err.getMessage();
  }

  private String extractURI(NativeWebRequest request) {
    HttpServletRequest nativeRequest = request.getNativeRequest(HttpServletRequest.class);
    String requestUri = nativeRequest != null ? nativeRequest.getRequestURI() : StringUtils.EMPTY;
    return requestUri;
  }

  private HttpStatus getMappedStatus(Throwable err) {
    if (err instanceof AccessDeniedException) {
      return HttpStatus.FORBIDDEN;
    }
    if (err instanceof BadCredentialsException) {
      return HttpStatus.UNAUTHORIZED;
    }
    return null;
  }

  private URI getPathValue(NativeWebRequest request) {
    if (request == null) {
      return URI.create("about:blank");
    }
    return URI.create(extractURI(request));
  }

  private HttpHeaders buildHeaders(Throwable err) {
    return err instanceof BadRequestAlertException
        ? HeaderUtil.createFailureAlert(
            "commission-service",
            true,
            ((BadRequestAlertException) err).getErrorKey(),
            ((BadRequestAlertException) err).getMessage())
        : null;
  }

  private boolean containsPackageName(String message) {

    // This list is for sure not complete
    return StringUtils.containsAny(
        message,
        "org.",
        "java.",
        "net.",
        "jakarta.",
        "javax.",
        "com.",
        "io.",
        "de.",
        "uy.com.geocom.geopos3.express.whatsapp");
  }
}
