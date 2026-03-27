package com.odonto.microservice.controller;

import com.odonto.microservice.dto.dentist.DentistMapper;
import com.odonto.microservice.dto.dentist.DentistRequestDTO;
import com.odonto.microservice.dto.dentist.DentistResponseDTO;
import com.odonto.microservice.entity.Dentist;
import com.odonto.microservice.entity.DentistSpecialty;
import com.odonto.microservice.exception.GlobalExceptionHandler;
import com.odonto.microservice.exception.dentist.DentistAlreadyExistsException;
import com.odonto.microservice.exception.dentist.DentistNotFoundException;
import com.odonto.microservice.service.DentistService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
public class DentistControllerTest {

    @Mock
    private DentistService dentistService;

    @Mock
    private DentistMapper dentistMapper;

    @InjectMocks
    private DentistController dentistController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    private Dentist mockDentist;
    private DentistRequestDTO mockRequestDTO;
    private DentistResponseDTO mockResponseDTO;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(dentistController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        objectMapper = new ObjectMapper();

        mockDentist = new Dentist(
                1,
                "Dr.",
                "Perez",
                "INO:123456",
                "+54928045343534",
                "dr.perez@gmail.com",
                List.of(DentistSpecialty.ODONTOLOGIA_GENERAL, DentistSpecialty.ORTODONCIA),
                null
        );
        mockRequestDTO = new DentistRequestDTO(
                "Dr.",
                "Perez",
                "INO:123456",
                "+54928045343534",
                "dr.perez@gmail.com",
                List.of(DentistSpecialty.ODONTOLOGIA_GENERAL, DentistSpecialty.ORTODONCIA)
        );
        mockResponseDTO = new DentistResponseDTO(
                1,
                "Dr.",
                "Perez",
                "INO:123456",
                "+54928045343534",
                "dr.perez@gmail.com",
                List.of(DentistSpecialty.ODONTOLOGIA_GENERAL, DentistSpecialty.ORTODONCIA)
        );
    }

    // --- POST /dentists ---

    @Test
    void createDentist_shouldReturn201() throws Exception {

        when(dentistMapper.toEntity(any(DentistRequestDTO.class))).thenReturn(mockDentist);
        when(dentistService.createDentist(mockDentist)).thenReturn(mockDentist);
        when(dentistMapper.toResponseDTO(mockDentist)).thenReturn(mockResponseDTO);

        mockMvc.perform(post("/dentists")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mockRequestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.lastName").value("Perez"))
                .andExpect(jsonPath("$.registration").value("INO:123456"));
    }

    @Test
    void createDentist_whenRegistrationAlreadyExists_shouldReturn409() throws Exception {

        when(dentistMapper.toEntity(any(DentistRequestDTO.class))).thenReturn(mockDentist);
        when(dentistService.createDentist(mockDentist)).thenThrow(new DentistAlreadyExistsException("INO:123456"));

        mockMvc.perform(post("/dentists")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mockRequestDTO)))
                .andExpect(status().isConflict());
    }

    @Test
    void createDentist_whenInvalidBody_shouldReturn400() throws Exception {

        DentistRequestDTO invalidDTO = new DentistRequestDTO(
                "",
                "",
                "",
                "",
                "not-an-email",
                null
        );

        mockMvc.perform(post("/dentists")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDTO)))
                .andExpect(status().isBadRequest());
    }

    // --- GET /dentists ---

    @Test
    void getAllDentists_shouldReturn200WithList() throws Exception {

        when(dentistService.getAllDentists()).thenReturn(List.of(mockDentist));
        when(dentistMapper.toResponseDTO(mockDentist)).thenReturn(mockResponseDTO);

        mockMvc.perform(get("/dentists"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].lastName").value("Perez"))
                .andExpect(jsonPath("$[0].registration").value("INO:123456"));
    }

    // --- GET /dentists/{id} ---

    @Test
    void getDentistById_whenDentistExists_shouldReturn200() throws Exception {

        when(dentistService.getDentistById(1)).thenReturn(Optional.of(mockDentist));
        when(dentistMapper.toResponseDTO(mockDentist)).thenReturn(mockResponseDTO);

        mockMvc.perform(get("/dentists/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.lastName").value("Perez"));
    }

    @Test
    void getDentistById_whenDentistNotFound_shouldReturn404() throws Exception {

        when(dentistService.getDentistById(99)).thenThrow(DentistNotFoundException.byId(99));

        mockMvc.perform(get("/dentists/99"))
                .andExpect(status().isNotFound());
    }

    // --- GET /dentists/registration/{reg} ---

    @Test
    void getDentistByRegistration_whenDentistExists_shouldReturn200() throws Exception {

        when(dentistService.getDentistByRegistration("INO:123456")).thenReturn(Optional.of(mockDentist));
        when(dentistMapper.toResponseDTO(mockDentist)).thenReturn(mockResponseDTO);

        mockMvc.perform(get("/dentists/registration/INO:123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registration").value("INO:123456"));
    }

    @Test
    void getDentistByRegistration_whenDentistNotFound_shouldReturn404() throws Exception {

        when(dentistService.getDentistByRegistration("INO:000000"))
                .thenThrow(DentistNotFoundException.byRegistration("INO:000000"));

        mockMvc.perform(get("/dentists/registration/INO:000000"))
                .andExpect(status().isNotFound());
    }

    // --- PUT /dentists/{id} ---

    @Test
    void updateDentist_whenDentistExists_shouldReturn200() throws Exception {

        when(dentistMapper.toEntity(any(DentistRequestDTO.class))).thenReturn(mockDentist);
        when(dentistService.updateDentist(any(Dentist.class))).thenReturn(mockDentist);
        when(dentistMapper.toResponseDTO(mockDentist)).thenReturn(mockResponseDTO);

        mockMvc.perform(put("/dentists/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mockRequestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastName").value("Perez"));
    }

    @Test
    void updateDentist_whenDentistNotFound_shouldReturn404() throws Exception {

        when(dentistMapper.toEntity(any(DentistRequestDTO.class))).thenReturn(mockDentist);
        when(dentistService.updateDentist(any(Dentist.class))).thenThrow(DentistNotFoundException.byId(99));

        mockMvc.perform(put("/dentists/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mockRequestDTO)))
                .andExpect(status().isNotFound());
    }

    // --- PATCH /dentists/{id} ---

    @Test
    void patchDentist_whenDentistExists_shouldReturn200() throws Exception {

        when(dentistMapper.toEntity(any(DentistRequestDTO.class))).thenReturn(mockDentist);
        when(dentistService.patchDentist(any(Integer.class), any(Dentist.class))).thenReturn(mockDentist);
        when(dentistMapper.toResponseDTO(mockDentist)).thenReturn(mockResponseDTO);

        mockMvc.perform(patch("/dentists/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mockRequestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastName").value("Perez"));
    }

    @Test
    void patchDentist_whenDentistNotFound_shouldReturn404() throws Exception {

        when(dentistMapper.toEntity(any(DentistRequestDTO.class))).thenReturn(mockDentist);
        when(dentistService.patchDentist(any(Integer.class), any(Dentist.class)))
                .thenThrow(DentistNotFoundException.byId(99));

        mockMvc.perform(patch("/dentists/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mockRequestDTO)))
                .andExpect(status().isNotFound());
    }

    // --- DELETE /dentists/{id} ---

    @Test
    void deleteDentist_whenDentistExists_shouldReturn204() throws Exception {

        when(dentistService.deleteDentist(1)).thenReturn(true);

        mockMvc.perform(delete("/dentists/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteDentist_whenDentistNotFound_shouldReturn404() throws Exception {

        when(dentistService.deleteDentist(99)).thenReturn(false);

        mockMvc.perform(delete("/dentists/99"))
                .andExpect(status().isNotFound());
    }
}
