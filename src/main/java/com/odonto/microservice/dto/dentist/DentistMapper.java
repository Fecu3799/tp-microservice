package com.odonto.microservice.dto.dentist;

import com.odonto.microservice.entity.Dentist;
import org.mapstruct.Mapper;
import org.springframework.boot.context.annotation.DeterminableImports;

@Mapper(componentModel = "spring")
public interface DentistMapper {

    Dentist toEntity(DentistRequestDTO dto);

    DentistResponseDTO toResponseDTO(Dentist dentist);
}
