package com.discover.schoolfee.billing.web;

import com.discover.schoolfee.billing.api.BillingRestController;
import com.discover.schoolfee.billing.application.BillingApplicationService.BillingExceptions;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.Map;

@RestControllerAdvice(basePackageClasses = BillingRestController.class)
public class BillingExceptionHandler {
    @ExceptionHandler(BillingExceptions.NotFound.class)
    ResponseEntity<?> notFound(BillingExceptions.NotFound ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("RESOURCE_NOT_FOUND", ex.getMessage()));
    }
    @ExceptionHandler(BillingExceptions.Conflict.class)
    ResponseEntity<?> conflict(BillingExceptions.Conflict ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error("BUSINESS_RULE_VIOLATION", ex.getMessage()));
    }
    private Map<String,Object> error(String code,String message) {
        return Map.of("timestamp", LocalDateTime.now(), "code", code, "message", message);
    }
}
