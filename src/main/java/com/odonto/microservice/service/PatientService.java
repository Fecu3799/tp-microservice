package com.odonto.microservice.service;

import com.odonto.microservice.entity.Address;
import com.odonto.microservice.entity.Patient;
import com.odonto.microservice.exception.patient.PatientAlreadyExistsException;
import com.odonto.microservice.exception.patient.PatientNotFoundException;
import com.odonto.microservice.repository.PatientRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class PatientService {

    private static final Logger logger = LoggerFactory.getLogger(PatientService.class);
    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    // METHODS

    public Patient createPatient(Patient patient) {
        if(patientRepository.findByCardId(patient.getCardId()).isPresent()) {
            logger.error("Paciente (DNI: {}) ya existe", patient.getCardId());
            throw new PatientAlreadyExistsException(patient.getCardId());
        }

        Patient created = patientRepository.save(patient);
        logger.info("Se creó el paciente con éxito (DNI: {})", patient.getCardId());
        return created;
    }

    public List<Patient> getAllPatients() {
        List<Patient> patients = patientRepository.findAll();
        logger.info("Se encontraron {} pacientes", patients.size());
        return patients;
    }

    public Optional<Patient> getPatientById(Integer patientId) {
        Optional<Patient> patient = patientRepository.findById(patientId);
        if(patient.isEmpty()) {
            logger.error("Paciente (ID: {}) no existe", patientId);
            throw PatientNotFoundException.byId(patientId);
        }
        logger.info("Paciente (ID: {}) encontrado", patientId);
        return patient;
    }

    public Optional<Patient> getPatientByCardId(String cardId) {
        Optional<Patient> patient = patientRepository.findByCardId(cardId);
        if(patient.isEmpty()) {
            logger.error("No existe el paciente (DNI: {})", cardId);
            throw PatientNotFoundException.byCardId(cardId);
        }

        logger.info("Paciente (DNI: {}) encontrado", cardId);
        return patient;
    }

    public Patient updatePatient(Patient patient) {
        if(patientRepository.findById(patient.getId()).isEmpty()) {
            logger.error("Paciente (ID: {}) no existe", patient.getId());
            throw PatientNotFoundException.byId(patient.getId());
        }

        Patient updated = patientRepository.save(patient);
        logger.info("Paciente (ID: {}) actualizado", patient.getId());
        return updated;
    }

    public Patient patchPatient(Integer id, Patient partialPatient) {
        Optional<Patient> patient = patientRepository.findById(id);
        if(patient.isEmpty()) {
            logger.error("Paciente (ID: {}) no existe", id);
            throw PatientNotFoundException.byId(id);
        }

        return patient.map(existing -> {
            if(partialPatient.getName() != null) existing.setName(partialPatient.getName());
            if(partialPatient.getLastName() != null) existing.setLastName(partialPatient.getLastName());
            if(partialPatient.getCardId() != null) existing.setCardId((partialPatient.getCardId()));
            if(partialPatient.getEntryDate() != null) existing.setEntryDate(partialPatient.getEntryDate());
            if(partialPatient.getPhone() != null) existing.setPhone(partialPatient.getPhone());
            if(partialPatient.getEmail() != null) existing.setEmail(partialPatient.getEmail());

            if(partialPatient.getAddress() != null) {
                Address existingAddress = existing.getAddress();
                Address partialAddress = partialPatient.getAddress();
                if(partialAddress.getStreet() != null) existingAddress.setStreet(partialAddress.getStreet());
                if(partialAddress.getNumber() != null) existingAddress.setNumber(partialAddress.getNumber());
                if(partialAddress.getLocation() != null) existingAddress.setLocation(partialAddress.getLocation());
                if(partialAddress.getProvince() != null) existingAddress.setProvince(partialAddress.getProvince());
                if(partialAddress.getPostalCode() != null) existingAddress.setPostalCode(partialAddress.getPostalCode());
            }
            logger.info("Paciente (ID: {}) actualizado parcialmente", id);
            return patientRepository.save(existing);
        }).orElseThrow();
    }

    public boolean deletePatient(Integer id) {
        if(patientRepository.existsById(id)) {
            patientRepository.deleteById(id);
            logger.warn("Paciente (ID: {}) eliminado", id);
            return true;
        }
        logger.warn("Paciente (ID: {}) no existe", id);
        return false;
    }
}
