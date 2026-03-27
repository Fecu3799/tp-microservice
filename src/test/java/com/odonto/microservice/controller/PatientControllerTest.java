package com.odonto.microservice.controller;

import com.odonto.microservice.dto.patient.PatientMapper;
import com.odonto.microservice.dto.patient.PatientRequestDTO;
import com.odonto.microservice.dto.patient.PatientResponseDTO;
import com.odonto.microservice.entity.Patient;
import com.odonto.microservice.exception.GlobalExceptionHandler;
import com.odonto.microservice.exception.patient.PatientAlreadyExistsException;
import com.odonto.microservice.exception.patient.PatientNotFoundException;
import com.odonto.microservice.service.PatientService;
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
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
public class PatientControllerTest {

    @Mock
    private PatientService patientService;

    @Mock
    private PatientMapper patientMapper;

    @InjectMocks
    private PatientController patientController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    private Patient mockPatient;
    private PatientRequestDTO mockRequestDTO;
    private PatientResponseDTO mockResponseDTO;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(patientController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        objectMapper = new ObjectMapper();

        mockPatient = new Patient(
                1,
                "Juan",
                "Perez",
                "12345678",
                LocalDate.parse("2024-01-01"),
                "1123456789",
                "juan@mail.com",
                null,
                null
        );

        mockRequestDTO = new PatientRequestDTO(
                "Juan",
                "Perez",
                "12345678",
                LocalDate.parse("2024-01-01"),
                "1123456789",
                "juan@mail.com",
                null
        );

        mockResponseDTO = new PatientResponseDTO(
                1,
                "Juan",
                "Perez",
                "12345678",
                LocalDate.parse("2024-01-01"),
                "1123456789",
                "juan@mail.com",
                null
        );
    }

    // --- POST /patients ---

    @Test
    void createPatient_shouldReturn201() throws Exception {

        when(patientMapper.toEntity(any(PatientRequestDTO.class))).thenReturn(mockPatient);
        when(patientService.createPatient(mockPatient)).thenReturn(mockPatient);
        when(patientMapper.toResponseDTO(mockPatient)).thenReturn(mockResponseDTO);

        mockMvc.perform(post("/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mockRequestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Juan"))
                .andExpect(jsonPath("$.cardId").value("12345678"));
    }

    @Test
    void createPatient_whenCardIdAlreadyExists_shouldReturn409() throws Exception {

        when(patientMapper.toEntity(any(PatientRequestDTO.class))).thenReturn(mockPatient);
        when(patientService.createPatient(mockPatient)).thenThrow(new PatientAlreadyExistsException("12345678"));

        mockMvc.perform(post("/patients")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(mockRequestDTO)))
                .andExpect(status().isConflict());
    }

    @Test
    void createPatient_whenInvalidBody_shouldReturn400() throws Exception {

        PatientRequestDTO invalidDTO = new PatientRequestDTO(
                "",
                "Perez",
                "abc",
                null,
                null,
                null,
                null
        );

        mockMvc.perform(post("/patients")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllPatients_shouldReturn200WithList() throws Exception {

        when(patientService.getAllPatients()).thenReturn(List.of(mockPatient));
        when(patientMapper.toResponseDTO(mockPatient)).thenReturn(mockResponseDTO);

        mockMvc.perform(get("/patients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Juan"))
                .andExpect(jsonPath("$[0].cardId").value("12345678"));
    }

    @Test
    void getPatientById_whenPatientExists_shouldReturn200() throws Exception {

        when(patientService.getPatientById(1)).thenReturn(Optional.of(mockPatient));
        when(patientMapper.toResponseDTO(mockPatient)).thenReturn(mockResponseDTO);

        mockMvc.perform(get("/patients/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Juan"));
    }

    @Test
    void getPatientById_whenPatientNotFound_shouldReturn404() throws Exception {

        when(patientService.getPatientById(99)).thenThrow(PatientNotFoundException.byId(99));

        mockMvc.perform(get("/patients/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getPatientByCardId_whenPatientExists_shouldReturn200() throws Exception {
        when(patientService.getPatientByCardId("12345678")).thenReturn(Optional.of(mockPatient));
        when(patientMapper.toResponseDTO(mockPatient)).thenReturn(mockResponseDTO);

        mockMvc.perform(get("/patients/card/12345678"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Juan"))
                .andExpect(jsonPath("$.cardId").value("12345678"));
    }

    @Test
    void getPatientByCardId_whenPatientNotFound_shouldReturn404() throws Exception {
        when(patientService.getPatientByCardId("312465")).thenThrow(PatientNotFoundException.byCardId("312465"));

        mockMvc.perform(get("/patients/card/312465"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updatePatient_whenPatientExists_shouldReturn200() throws Exception {

        when(patientMapper.toEntity(any(PatientRequestDTO.class))).thenReturn(mockPatient);
        when(patientService.updatePatient(any(Patient.class))).thenReturn(mockPatient);
        when(patientMapper.toResponseDTO(mockPatient)).thenReturn(mockResponseDTO);

        mockMvc.perform(put("/patients/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(mockRequestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Juan"));
    }

    @Test
    void updatePatient_whenPatientNotFound_shouldReturn404() throws Exception {

        when(patientMapper.toEntity(any(PatientRequestDTO.class))).thenReturn(mockPatient);
        when(patientService.updatePatient(any(Patient.class))).thenThrow(new PatientNotFoundException("No existe el paciente"));

        mockMvc.perform(put("/patients/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mockRequestDTO)))
                .andExpect(status().isNotFound());
    }

    @Test
    void patchPatient_whenPatientExists_shouldReturn200() throws Exception {
        when(patientMapper.toEntity(any(PatientRequestDTO.class))).thenReturn(mockPatient);
        when(patientService.patchPatient(any(Integer.class), any(Patient.class))).thenReturn(mockPatient);
        when(patientMapper.toResponseDTO(mockPatient)).thenReturn(mockResponseDTO);

        mockMvc.perform(patch("/patients/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(mockRequestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Juan"));
    }

    @Test
    void patchPatient_whenPatientNotFound_shouldReturn404() throws Exception {
        when(patientMapper.toEntity(any(PatientRequestDTO.class))).thenReturn(mockPatient);
        when(patientService.patchPatient(any(Integer.class), any(Patient.class))).thenThrow(PatientNotFoundException.byId(99));

        mockMvc.perform(patch("/patients/99")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(mockRequestDTO)))
                .andExpect(status().isNotFound());
    }

    // --- DELETE /patients/{id} ---

    @Test
    void deletePatient_whenPatientExists_shouldReturn204() throws Exception {
        when(patientService.deletePatient(1)).thenReturn(true);

        mockMvc.perform(delete("/patients/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deletePatient_whenPatientNotFound_shouldReturn404() throws Exception {
        when(patientService.deletePatient(99)).thenReturn(false);

        mockMvc.perform(delete("/patients/99"))
                .andExpect(status().isNotFound());
    }

}

/*

    - Endpoints que responden
    - Codigos HTTP que devuelven
    - Cómo viene la respuesta
    - Si serializa/deserializa correctamente
    - Codigos de excepcion 4xx

 */
