package com.odonto.microservice.exception.dentist;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class DentistAlreadyExistsException extends RuntimeException {
    public DentistAlreadyExistsException(String matricula) {
        super("Ya existe un odontólogo con matrícula: " + matricula);
    }
}
