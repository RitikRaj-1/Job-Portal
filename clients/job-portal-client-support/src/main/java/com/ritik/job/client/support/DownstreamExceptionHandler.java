package com.ritik.job.client.support;

import com.ritik.job.dto.response.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class DownstreamExceptionHandler {

  private static final Logger log = LoggerFactory.getLogger(DownstreamExceptionHandler.class);

  @ExceptionHandler(DownstreamServiceException.class)
  public ResponseEntity<ApiResponse> handle(DownstreamServiceException exception) {
    log.warn("Downstream service call failed: {}", exception.getMessage());
    HttpStatus status = exception.indicatesNotFound()
      ? HttpStatus.NOT_FOUND
      : exception.getStatus() >= 400 && exception.getStatus() < 500
        ? HttpStatus.BAD_GATEWAY
        : HttpStatus.SERVICE_UNAVAILABLE;
    return ResponseEntity.status(status)
      .body(new ApiResponse("A required service could not complete the request", false));
  }
}
