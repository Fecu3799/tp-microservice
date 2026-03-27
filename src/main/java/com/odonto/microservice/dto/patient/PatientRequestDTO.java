package com.odonto.microservice.dto.patient;

import com.odonto.microservice.dto.address.AddressRequestDTO;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PatientRequestDTO {

    @NotBlank
    private String name;

    @NotBlank
    private String lastName;

    @Pattern(regexp = "\\d{7,8}", message = "El DNI debe tener 7 u 8 dígitos")
    private String cardId;

    @NotNull(message = "Debe ingresar una fecha de ingreso")
    @PastOrPresent(message = "La fecha no puede ser futura")
    private LocalDate entryDate;

    @NotBlank
    private String phone;

    @Email(message = "El email no tiene un formato válido")
    @NotBlank
    private String email;

    private AddressRequestDTO address;
}
