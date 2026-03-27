package com.odonto.microservice.dto.patient;

import com.odonto.microservice.entity.Patient;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PatientMapper {

    Patient toEntity(PatientRequestDTO dto);

    PatientResponseDTO toResponseDTO(Patient patient);
}
