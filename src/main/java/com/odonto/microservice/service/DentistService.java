package com.odonto.microservice.service;

import com.odonto.microservice.entity.Dentist;
import com.odonto.microservice.exception.dentist.DentistAlreadyExistsException;
import com.odonto.microservice.exception.dentist.DentistNotFoundException;
import com.odonto.microservice.repository.DentistRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DentistService {

    private static final Logger logger = LoggerFactory.getLogger(DentistService.class);
    private final DentistRepository dentistRepository;

    public DentistService(DentistRepository dentistRepository) {
        this.dentistRepository = dentistRepository;
    }

    public Dentist createDentist(Dentist dentist) {
        if(dentistRepository.findByRegistration(dentist.getRegistration()).isPresent()) {
            logger.error("Dentista (Matricula: {}) ya existe", dentist.getRegistration());
            throw new DentistAlreadyExistsException(dentist.getRegistration());
        }

        Dentist created = dentistRepository.save(dentist);
        logger.info("Se creó con éxito el odontólogo (Matricula: {})", created.getRegistration());
        return created;
    }

    public List<Dentist> getAllDentists() {
        List<Dentist> dentists = dentistRepository.findAll();
        logger.info("Se encontraron {} odontólogos", dentists.size());
        return dentists;
    }

    public Optional<Dentist> getDentistById(Integer id) {
        Optional<Dentist> dentist = dentistRepository.findById(id);
        if(dentist.isEmpty()) {
            logger.error("No existe odontólogo (ID: {})", id);
            throw DentistNotFoundException.byId(id);
        }
        logger.info("Odontologo (ID: {}) encontrado", id);
        return dentist;
    }

    public Optional<Dentist> getDentistByRegistration(String registration) {
        Optional<Dentist> dentist = dentistRepository.findByRegistration(registration);
        if(dentist.isEmpty()) {
            logger.error("No existe el odontólogo - Matricula: {}", registration);
            throw DentistNotFoundException.byRegistration(registration);
        }
        logger.info("Odontólogo (Matricula: {}) encontrado", registration);
        return dentist;
    }

    public Dentist updateDentist(Dentist dentist) {
        if(dentistRepository.findById(dentist.getId()).isEmpty()) {
            logger.error("Odontólogo (ID: {}) no existe", dentist.getId());
            throw DentistNotFoundException.byId(dentist.getId());
        }

        Dentist updated = dentistRepository.save(dentist);
        logger.info("Odontólogo (MN: {}) actualizado", updated.getRegistration());
        return updated;
    }

    public Dentist patchDentist(Integer id, Dentist partialDentist) {
        Optional<Dentist> dentist = dentistRepository.findById(id);
        if(dentist.isEmpty()) {
            logger.error("Dentista (ID: {}) no existe", id);
            throw DentistNotFoundException.byId(id);
        }

        return dentist.map(existing -> {
            if(partialDentist.getName() != null) existing.setName(partialDentist.getName());
            if(partialDentist.getLastName() != null) existing.setLastName(partialDentist.getLastName());
            if(partialDentist.getRegistration() != null) existing.setRegistration(partialDentist.getRegistration());
            if(partialDentist.getEmail() != null) existing.setEmail(partialDentist.getEmail());
            if(partialDentist.getPhone() != null) existing.setPhone(partialDentist.getPhone());
            if(partialDentist.getSpecialties() != null) existing.setSpecialties(partialDentist.getSpecialties());
        logger.info("Dentista (ID: {}) actualizado parcialmente", id);
        return dentistRepository.save(existing);
        }).orElseThrow();
    }

    public boolean deleteDentist(Integer id) {
        if(dentistRepository.existsById(id)) {
            dentistRepository.deleteById(id);
            logger.warn("Dentista (ID: {}) eliminado", id);
            return true;
        }
        logger.warn("Dentista (ID: {}) no existe", id);
        return false;
    }
}