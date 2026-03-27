package com.odonto.microservice.exception.dentist;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class DentistNotFoundException extends RuntimeException {
    public DentistNotFoundException(String message) {
        super(message);
    }

    public static DentistNotFoundException byId(Integer id) {
        return new DentistNotFoundException("No existe el odontologo - ID: " + id);
    }

    public static DentistNotFoundException byRegistration(String registration) {
        return new DentistNotFoundException("No existe el odontologo - Matricula: " + registration);
    }
}
