package com.dhanush.orderingservices.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
@ExceptionHandler(InventoryException.class)
public ResponseEntity<ErrorResponseDTO> handleInventoryException(InventoryException ex){
    log.error("Exception Caught in handleRequestBodyError : {}",ex.getMessage());
ErrorBlock errorBlock= ErrorBlock.builder()
        .id(ex.getError().getId())
        .name_space(ex.getError().getName_space())
        .message(ex.getError().getMessage())
        .build();
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ErrorResponseDTO(errorBlock));
}
    @ExceptionHandler(PaymentException.class)
    public ResponseEntity<ErrorResponseDTO> handlePaymentException(PaymentException ex){
        log.error("Exception Caught in handleRequestBodyError : {}",ex.getMessage());
        ErrorBlock errorBlock= ErrorBlock.builder()
                .id(ex.getError().getId())
                .name_space(ex.getError().getName_space())
                .message(ex.getError().getMessage())
                .build();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ErrorResponseDTO(errorBlock));
    }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDTO> handleException(Exception ex){
        log.error("Exception Caught in handleRequestBodyError : {}",ex.getMessage());
        ErrorBlock errorBlock= ErrorBlock.builder()
                .id("1001")
                .name_space("cxp-ordering-services")
                .message(ex.getMessage())
                .build();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ErrorResponseDTO(errorBlock));
    }
}
