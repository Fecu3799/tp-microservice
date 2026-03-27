package com.odonto.microservice.service;

import com.odonto.microservice.entity.Address;
import com.odonto.microservice.entity.Patient;
import com.odonto.microservice.exception.patient.PatientAlreadyExistsException;
import com.odonto.microservice.exception.patient.PatientNotFoundException;
import com.odonto.microservice.repository.PatientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PatientServiceTest {

    @Mock
    private PatientRepository patientRepository;

    @InjectMocks
    private PatientService patientService;

    private Address mockAddress;
    private Patient mockPatient;
    private Patient partialPatient;

    @BeforeEach
    void setup() {
        mockAddress = new Address(
                1,
                "Avenida Siempreviva",
                "123",
                "Springfield",
                "Missouri",
                "1234"
        );
        mockPatient = new Patient(
                1,
                "Juan",
                "Perez",
                "12345678",
                LocalDate.parse("2024-01-01"),
                "1123456789",
                "juan@mail.com",
                mockAddress,
                null
        );
        partialPatient = new Patient(
                null,
                "Carlos",
                null,
                null,
                null,
                null,
                null,
                null,
                null
        );
    }

    // --- CREATE ---

    @Test
    void createPatient_whenCreatePatient_shouldReturnPatient() {

        when(patientRepository.findByCardId(mockPatient.getCardId()))
                .thenReturn(Optional.empty());
        when(patientRepository.save(mockPatient)).thenReturn(mockPatient);

        Patient result = patientService.createPatient(mockPatient);

        assertEquals("Juan", result.getName());
    }

    @Test
    void createPatient_whenCardIdAlreadyExists_shouldThrowException() {
        when(patientRepository.findByCardId(mockPatient.getCardId())).thenReturn(Optional.of(mockPatient));

        assertThrows(PatientAlreadyExistsException.class, () -> {
            patientService.createPatient(mockPatient);
        });
    }

    @Test
    void getAllPatients_whenPatientsExists_shouldReturnAllPatients() {

        Patient mockPatient2 = new Patient(
                2,
                "Lucia",
                "Pereyra",
                "98765432",
                LocalDate.parse("2024-02-01"),
                "1198765432",
                "lucia@mail.com",
                new Address(2, "Avenida Nuncamuerta", "456", "Springfield", "Missouri", "5678"),
                null
        );

        when(patientRepository.findAll()).thenReturn(List.of(mockPatient, mockPatient2));

        List<Patient> result = patientService.getAllPatients();

        assertEquals(2, result.size());
        assertEquals("Juan", result.get(0).getName());
        assertEquals("Lucia", result.get(1).getName());
    }

    @Test
    void getPatientById_whenPatientExists_shouldReturnPatient() {

        when(patientRepository.findById(1)).thenReturn(Optional.of(mockPatient));

        Optional<Patient> result = patientService.getPatientById(mockPatient.getId());

        assertTrue(result.isPresent());
        assertEquals("Juan", result.get().getName());
    }

    @Test
    void getPatientById_whenPatientNotExists_shouldThrowException() {

        when(patientRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(PatientNotFoundException.class, () -> {
            patientService.getPatientById(99);
        });
    }

    @Test
    void getPatientByCardId_whenPatientExists_shouldReturnPatient() {

        when(patientRepository.findByCardId(mockPatient.getCardId())).thenReturn(Optional.of(mockPatient));

        Optional<Patient> result = patientService.getPatientByCardId(mockPatient.getCardId());

        assertTrue(result.isPresent());
        assertEquals("12345678", result.get().getCardId());
    }

    @Test
    void getPatientByCardId_whenPatientNotExists_shouldThrowException() {

        when(patientRepository.findByCardId("00000000")).thenReturn(Optional.empty());

        assertThrows(PatientNotFoundException.class, () -> {
            patientService.getPatientByCardId("00000000");
        });
    }

    @Test
    void updatePatient_whenPatientExists_shouldReturnUpdatedPatient() {

        when(patientRepository.findById(1)).thenReturn(Optional.of(mockPatient));
        when(patientRepository.save(mockPatient)).thenReturn(mockPatient);

        Patient result = patientService.updatePatient(mockPatient);

        assertEquals("Juan", result.getName());
    }

    @Test
    void updatePatient_whenPatientNotExists_shouldThrowException() {

        Patient nonExistentPatient = new Patient(99, "Ghost", "Patient", "11111111", LocalDate.now(), "1100000000", "ghost@mail.com", mockAddress, null);
        when(patientRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(PatientNotFoundException.class, () -> {
            patientService.updatePatient(nonExistentPatient);
        });
    }

    @Test
    void patchPatient_whenPatientExists_shouldReturnPatchedPatient() {

        when(patientRepository.findById(1)).thenReturn(Optional.of(mockPatient));
        when(patientRepository.save(mockPatient)).thenReturn(mockPatient);

        Patient result = patientService.patchPatient(1, partialPatient);

        assertEquals("Carlos", result.getName());
    }

    @Test
    void patchPatient_whenPatientNotExists_shouldThrowException() {

        when(patientRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(PatientNotFoundException.class, () -> {
            patientService.patchPatient(99, partialPatient);
        });
    }

    @Test
    void deletePatient_whenPatientExists_shouldReturnTrue() {

        when(patientRepository.existsById(1)).thenReturn(true);

        boolean result = patientService.deletePatient(1);

        assertTrue(result);
        verify(patientRepository).deleteById(1);
    }

    @Test
    void deletePatient_whenPatientNotExists_shouldReturnFalse() {

        when(patientRepository.existsById(99)).thenReturn(false);

        boolean result = patientService.deletePatient(99);

        assertFalse(result);
    }
}
