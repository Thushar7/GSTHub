package com.example.GSTHub.Controller;

import com.example.GSTHub.DTO.ApiDtos.ApiError;
import com.example.GSTHub.Service.ConflictException;
import com.example.GSTHub.Service.ResourceNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.time.LocalDateTime;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResourceNotFoundException.class) public ResponseEntity<ApiError> notFound(ResourceNotFoundException e,HttpServletRequest r) { return error(HttpStatus.NOT_FOUND,e.getMessage(),r); }
    @ExceptionHandler({ConflictException.class,DataIntegrityViolationException.class}) public ResponseEntity<ApiError> conflict(Exception e,HttpServletRequest r) { String message=e instanceof ConflictException?e.getMessage():"The request conflicts with existing data or related records"; return error(HttpStatus.CONFLICT,message,r); }
    @ExceptionHandler({IllegalArgumentException.class,MethodArgumentNotValidException.class,HttpMessageNotReadableException.class,ConstraintViolationException.class}) public ResponseEntity<ApiError> badRequest(Exception e,HttpServletRequest r) {
        String message=e instanceof MethodArgumentNotValidException v?v.getBindingResult().getFieldErrors().stream().map(x->x.getField()+": "+x.getDefaultMessage()).collect(Collectors.joining("; ")):e instanceof ConstraintViolationException?"Request parameters are invalid":e instanceof HttpMessageNotReadableException?"Request body is invalid or has incorrect field types":e.getMessage();
        return error(HttpStatus.BAD_REQUEST,message,r);
    }
    @ExceptionHandler(Exception.class) public ResponseEntity<ApiError> internal(Exception e,HttpServletRequest r) { return error(HttpStatus.INTERNAL_SERVER_ERROR,"An unexpected server error occurred",r); }
    private ResponseEntity<ApiError> error(HttpStatus status,String message,HttpServletRequest request) { return ResponseEntity.status(status).body(new ApiError(LocalDateTime.now(),status.value(),status.getReasonPhrase(),message,request.getRequestURI())); }
}
