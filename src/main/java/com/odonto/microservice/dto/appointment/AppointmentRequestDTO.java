package com.odonto.microservice.dto.appointment;

import com.odonto.microservice.dto.dentist.DentistRequestDTO;
import com.odonto.microservice.dto.patient.PatientRequestDTO;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentRequestDTO {

    private PatientRequestDTO patient;

    private DentistRequestDTO dentist;

    @NotNull(message = "Debe ingresar una fecha de turno")
    @Future(message = "La fecha debe ser futura")
    private LocalDate date;
}
