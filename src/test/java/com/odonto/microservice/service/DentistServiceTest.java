package com.odonto.microservice.service;

import com.odonto.microservice.entity.Dentist;
import com.odonto.microservice.entity.DentistSpecialty;
import com.odonto.microservice.repository.DentistRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.Optional;
import com.odonto.microservice.exception.dentist.DentistAlreadyExistsException;
import com.odonto.microservice.exception.dentist.DentistNotFoundException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class DentistServiceTest {

    @Mock
    DentistRepository dentistRepository;

    @InjectMocks
    DentistService dentistService;

    private Dentist mockDentist;
    private Dentist partialDentist;


    @BeforeEach
    void setup() {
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
        partialDentist = new Dentist(
                null,
                "Dr. Pablo",
                null,
                null,
                null,
                null,
                List.of(DentistSpecialty.CIRUGIA_ORAL),
                null
        );
    }

    // --- CREATE ---

    @Test
    void createDentist_whenCreateDentist_shouldReturnDentist() {

        when(dentistRepository.findByRegistration(mockDentist.getRegistration()))
                .thenReturn(Optional.empty());
        when(dentistRepository.save(mockDentist)).thenReturn(mockDentist);

        Dentist result = dentistService.createDentist(mockDentist);

        assertEquals("Perez", result.getLastName());
    }

    @Test
    void createDentist_whenRegistrationAlreadyExists_shouldThrowException() {

        when(dentistRepository.findByRegistration(mockDentist.getRegistration()))
                .thenReturn(Optional.of(mockDentist));

        assertThrows(DentistAlreadyExistsException.class, () -> {
            dentistService.createDentist(mockDentist);
        });
    }

    // --- GET ALL ---

    @Test
    void getAllDentists_whenDentistsExist_shouldReturnAllDentists() {

        Dentist mockDentist2 = new Dentist(
                2,
                "Dra.",
                "Lopez",
                "INO:654321",
                "+54911111111",
                "dra.lopez@gmail.com",
                List.of(DentistSpecialty.ENDODONCIA),
                null
        );

        when(dentistRepository.findAll()).thenReturn(List.of(mockDentist, mockDentist2));

        List<Dentist> result = dentistService.getAllDentists();

        assertEquals(2, result.size());
        assertEquals("Perez", result.get(0).getLastName());
        assertEquals("Lopez", result.get(1).getLastName());
    }

    // --- GET BY ID ---

    @Test
    void getDentistById_whenDentistExists_shouldReturnDentist() {

        when(dentistRepository.findById(1)).thenReturn(Optional.of(mockDentist));

        Optional<Dentist> result = dentistService.getDentistById(mockDentist.getId());

        assertTrue(result.isPresent());
        assertEquals("Perez", result.get().getLastName());
    }

    @Test
    void getDentistById_whenDentistNotExists_shouldThrowException() {

        when(dentistRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(DentistNotFoundException.class, () -> {
            dentistService.getDentistById(99);
        });
    }

    // --- GET BY REGISTRATION ---

    @Test
    void getDentistByRegistration_whenDentistExists_shouldReturnDentist() {

        when(dentistRepository.findByRegistration(mockDentist.getRegistration()))
                .thenReturn(Optional.of(mockDentist));

        Optional<Dentist> result = dentistService.getDentistByRegistration(mockDentist.getRegistration());

        assertTrue(result.isPresent());
        assertEquals("INO:123456", result.get().getRegistration());
    }

    @Test
    void getDentistByRegistration_whenDentistNotExists_shouldThrowException() {

        when(dentistRepository.findByRegistration("INO:000000")).thenReturn(Optional.empty());

        assertThrows(DentistNotFoundException.class, () -> {
            dentistService.getDentistByRegistration("INO:000000");
        });
    }

    // --- UPDATE ---

    @Test
    void updateDentist_whenDentistExists_shouldReturnUpdatedDentist() {

        when(dentistRepository.findById(1)).thenReturn(Optional.of(mockDentist));
        when(dentistRepository.save(mockDentist)).thenReturn(mockDentist);

        Dentist result = dentistService.updateDentist(mockDentist);

        assertEquals("Perez", result.getLastName());
    }

    @Test
    void updateDentist_whenDentistNotExists_shouldThrowException() {

        Dentist nonExistentDentist = new Dentist(99, "Ghost", "Dentist", "INO:000000",
                "+540000000", "ghost@mail.com", List.of(DentistSpecialty.ODONTOLOGIA_GENERAL), null);
        when(dentistRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(DentistNotFoundException.class, () -> {
            dentistService.updateDentist(nonExistentDentist);
        });
    }

    // --- PATCH ---

    @Test
    void patchDentist_whenDentistExists_shouldReturnPatchedDentist() {

        when(dentistRepository.findById(1)).thenReturn(Optional.of(mockDentist));
        when(dentistRepository.save(mockDentist)).thenReturn(mockDentist);

        Dentist result = dentistService.patchDentist(1, partialDentist);

        assertEquals("Dr. Pablo", result.getName());
        assertEquals(List.of(DentistSpecialty.CIRUGIA_ORAL), result.getSpecialties());
    }

    @Test
    void patchDentist_whenDentistNotExists_shouldThrowException() {

        when(dentistRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(DentistNotFoundException.class, () -> {
            dentistService.patchDentist(99, partialDentist);
        });
    }

    // --- DELETE ---

    @Test
    void deleteDentist_whenDentistExists_shouldReturnTrue() {

        when(dentistRepository.existsById(1)).thenReturn(true);

        boolean result = dentistService.deleteDentist(1);

        assertTrue(result);
        verify(dentistRepository).deleteById(1);
    }

    @Test
    void deleteDentist_whenDentistNotExists_shouldReturnFalse() {

        when(dentistRepository.existsById(99)).thenReturn(false);

        boolean result = dentistService.deleteDentist(99);

        assertFalse(result);
    }
}
