package com.odonto.microservice.dto.appointment;

import com.odonto.microservice.dto.dentist.DentistResponseDTO;
import com.odonto.microservice.dto.patient.PatientResponseDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentResponseDTO {

    private Integer id;
    private PatientResponseDTO patient;
    private DentistResponseDTO dentist;
    private LocalDate date;
}
