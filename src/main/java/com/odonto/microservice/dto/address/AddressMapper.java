package com.odonto.microservice.dto.address;

import com.odonto.microservice.entity.Address;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AddressMapper {

    Address toEntity(AddressRequestDTO dto);

    AddressResponseDTO toResponseDTO(Address address);
}
