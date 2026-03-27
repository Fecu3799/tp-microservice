package com.odonto.microservice.dto.address;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddressRequestDTO {

    @NotBlank
    private String street;
    @NotBlank
    private String number;
    @NotBlank
    private String location;
    @NotBlank
    private String province;
    @NotBlank
    private String postalCode;
}
