package com.example.demo.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ResponseStatusException;
import com.example.demo.dto.ResponseDTO;
import reactor.core.publisher.Mono;
import static com.example.demo.constants.ResponseStatus.*;
import static com.example.demo.constants.HttpStatusConstants.*;

@ControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(ResponseStatusException.class)
    public Mono<ResponseDTO<String>> handleResponseStatus(ResponseStatusException ex) {
        return Mono.just(new ResponseDTO<>(ERROR, ex.getReason()));
    }

    @ExceptionHandler(Exception.class)
    public Mono<ResponseDTO<String>> handleGeneric(Exception ex) {
        return Mono.just(new ResponseDTO<>(ERROR, "Internal server error"));
    }
    
    @ExceptionHandler(NoHealthyServerException.class)
    public Mono<ResponseEntity<ResponseDTO<String>>> handleNoHealthyServer(NoHealthyServerException ex) {
        return Mono.just(
                ResponseEntity.status(SERVICE_UNAVAILABLE)
                        .body(new ResponseDTO<>(ERROR, ex.getMessage()))
        );
    }
    
    
    @ExceptionHandler(WebExchangeBindException.class)
    public Mono<ResponseDTO<String>> handleValidationException(WebExchangeBindException ex) {
        String msg = ex.getFieldErrors().stream()
                       .map(e -> e.getDefaultMessage())
                       .findFirst().orElse("Validation error");
        return Mono.just(new ResponseDTO<>(ERROR, msg));
    }
}