package com.tomato.live.exception;
import com.tomato.live.dto.ApiError; import jakarta.servlet.http.HttpServletRequest; import org.springframework.http.*; import org.springframework.web.bind.MethodArgumentNotValidException; import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime; import java.util.*;
@RestControllerAdvice
public class GlobalExceptionHandler {
 @ExceptionHandler(NoSuchElementException.class) ResponseEntity<ApiError> notFound(Exception e,HttpServletRequest r){return response(HttpStatus.NOT_FOUND,e.getMessage(),r,Map.of());}
 @ExceptionHandler(IllegalArgumentException.class) ResponseEntity<ApiError> badRequest(Exception e,HttpServletRequest r){return response(HttpStatus.BAD_REQUEST,e.getMessage(),r,Map.of());}
 @ExceptionHandler(IllegalStateException.class) ResponseEntity<ApiError> conflict(Exception e,HttpServletRequest r){return response(HttpStatus.CONFLICT,e.getMessage(),r,Map.of());}
 @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<ApiError> validation(MethodArgumentNotValidException e,HttpServletRequest r){Map<String,String> m=new HashMap<>();e.getBindingResult().getFieldErrors().forEach(x->m.put(x.getField(),x.getDefaultMessage()));return response(HttpStatus.BAD_REQUEST,"Validation failed",r,m);}
 @ExceptionHandler(Exception.class) ResponseEntity<ApiError> other(Exception e,HttpServletRequest r){return response(HttpStatus.INTERNAL_SERVER_ERROR,"Unexpected server error",r,Map.of());}
 private ResponseEntity<ApiError> response(HttpStatus s,String m,HttpServletRequest r,Map<String,String> v){return ResponseEntity.status(s).body(new ApiError(LocalDateTime.now(),s.value(),s.getReasonPhrase(),m,v,r.getRequestURI()));}
}
