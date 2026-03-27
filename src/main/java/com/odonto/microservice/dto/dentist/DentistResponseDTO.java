package com.odonto.microservice.dto.dentist;

import com.odonto.microservice.entity.DentistSpecialty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DentistResponseDTO {
    private Integer id;
    private String name;
    private String lastName;
    private String registration;
    private String phone;
    private String email;
    private List<DentistSpecialty> specialties;
}
