package com.odonto.microservice.dto.appointment;

import com.odonto.microservice.entity.Appointment;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AppointmentMapper {

    Appointment toEntity(AppointmentRequestDTO dto);

    AppointmentResponseDTO toResponseDTO(Appointment appointment);
}
