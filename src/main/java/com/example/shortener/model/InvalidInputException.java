package com.example.shortener.model;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.BAD_REQUEST)
public class InvalidInputException extends ModelException {
    public InvalidInputException(String message) {
        super(message);
    }
}
