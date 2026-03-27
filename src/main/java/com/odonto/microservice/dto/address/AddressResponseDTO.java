package com.odonto.microservice.dto.address;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddressResponseDTO {

    private String street;
    private String number;
    private String location;
    private String province;
    private String postalCode;

}
