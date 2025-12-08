package com.udhayan.flagship.exception;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    @ResponseBody
    public Map<String, Object> handleException(Exception e) {
        e.printStackTrace(); // log full stacktrace
        return Map.of(
                "error", e.getMessage(),
                "exception", e.getClass().getName()
        );
    }
}
