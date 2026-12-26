package com.bank.security.controller;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.time.OffsetDateTime;
import java.util.Map;
import org.springframework.web.client.RestClientException;
@RestControllerAdvice public class ApiExceptionHandler {
 @ExceptionHandler(IllegalArgumentException.class) @ResponseStatus(HttpStatus.BAD_REQUEST)
 public Map<String,Object> badRequest(IllegalArgumentException e){return Map.of("timestamp",OffsetDateTime.now(),"status",400,"error","Bad Request","message",e.getMessage());}
 @ExceptionHandler(RestClientException.class) @ResponseStatus(HttpStatus.BAD_GATEWAY)
 public Map<String,Object> biometricServiceError(RestClientException e){return Map.of("timestamp",OffsetDateTime.now(),"status",502,"error","Biometric Service Error","message","Could not complete the request to the Python biometric service. Check that it is running on port 8001.");}
 @ExceptionHandler(IllegalStateException.class) @ResponseStatus(HttpStatus.CONFLICT)
 public Map<String,Object> conflict(IllegalStateException e){return Map.of("timestamp",OffsetDateTime.now(),"status",409,"error","Conflict","message",e.getMessage());}
}
