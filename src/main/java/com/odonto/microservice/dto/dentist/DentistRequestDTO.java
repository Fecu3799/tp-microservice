package com.odonto.microservice.dto.dentist;

import com.odonto.microservice.entity.DentistSpecialty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DentistRequestDTO {

    @NotBlank
    private String name;

    @NotBlank
    private String lastName;

    @NotBlank
    private String registration;

    @NotBlank
    private String phone;

    @NotBlank
    @Email(message = "Debe ingresar un email válido")
    private String email;

    @NotEmpty
    private List<DentistSpecialty> specialties;
}
