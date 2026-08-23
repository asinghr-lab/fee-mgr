package com.discover.schoolfee.school.web;

import com.discover.schoolfee.school.api.SchoolRestController;
import com.discover.schoolfee.school.application.SchoolExceptions;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.Map;

@RestControllerAdvice(basePackageClasses = SchoolRestController.class)
public class SchoolExceptionHandler {
 @ExceptionHandler(SchoolExceptions.Duplicate.class) ResponseEntity<?> duplicate(SchoolExceptions.Duplicate ex){return ResponseEntity.status(HttpStatus.CONFLICT).body(error("DUPLICATE_RESOURCE",ex.getMessage()));}
 @ExceptionHandler(SchoolExceptions.NotFound.class) ResponseEntity<?> notFound(SchoolExceptions.NotFound ex){return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("RESOURCE_NOT_FOUND",ex.getMessage()));}
 private Map<String,Object> error(String code,String message){return Map.of("timestamp",LocalDateTime.now(),"code",code,"message",message);}
}
