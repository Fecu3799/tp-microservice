package com.odonto.microservice.exception.patient;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class PatientNotFoundException extends RuntimeException {

    public PatientNotFoundException(String message) {
        super(message);
    }

    public static PatientNotFoundException byId(Integer id) {
        return new PatientNotFoundException("No existe el paciente con id (" + id + ")");
    }

    public static PatientNotFoundException byCardId(String cardId) {
        return new PatientNotFoundException("No existe el paciente con DNI (" + cardId + ")");
    }
}
