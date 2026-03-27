package com.odonto.microservice.dto.patient;

import com.odonto.microservice.dto.address.AddressResponseDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PatientResponseDTO {

    private Integer id;
    private String name;
    private String lastName;
    private String cardId;
    private LocalDate entryDate;
    private String phone;
    private String email;
    private AddressResponseDTO address;
}
