package com.odonto.microservice.controller;

import com.odonto.microservice.dto.dentist.DentistMapper;
import com.odonto.microservice.dto.dentist.DentistRequestDTO;
import com.odonto.microservice.dto.dentist.DentistResponseDTO;
import com.odonto.microservice.entity.Dentist;
import com.odonto.microservice.service.DentistService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/dentists")
@Tag(name = "Odontólogos", description = "ABM de odontólogos de la clínica")
public class DentistController {

    private static final Logger logger = LoggerFactory.getLogger(DentistController.class);
    private final DentistService dentistService;
    private final DentistMapper dentistMapper;

    public DentistController(DentistService dentistService, DentistMapper dentistMapper) {
        this.dentistService = dentistService;
        this.dentistMapper = dentistMapper;
    }

    @PostMapping
    public ResponseEntity<DentistResponseDTO> createDentist(@Valid @RequestBody DentistRequestDTO dto) {
        logger.debug("Request recibido - POST /dentists");
        Dentist dentist = dentistMapper.toEntity(dto);
        Dentist created = dentistService.createDentist(dentist);
        return ResponseEntity.status(HttpStatus.CREATED).body(dentistMapper.toResponseDTO(created));
    }

    @GetMapping
    public ResponseEntity<List<DentistResponseDTO>> getDentists() {
        logger.debug("Request recibido - GET /dentists");
        List<DentistResponseDTO> dentists = dentistService.getAllDentists().stream()
                .map(dentistMapper::toResponseDTO)
                .toList();
        return ResponseEntity.ok(dentists);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DentistResponseDTO> getDentistById(@PathVariable Integer id) {
        logger.debug("Request recibido - GET /dentists/{id}");
        Dentist dentist = dentistService.getDentistById(id).orElseThrow();
        return ResponseEntity.ok(dentistMapper.toResponseDTO(dentist));
    }

    @GetMapping("/registration/{reg}")
    public ResponseEntity<DentistResponseDTO> getDentistByRegistration(@PathVariable String reg) {
        logger.debug("Request recibido - GET /dentists/registration/{reg}");
        Dentist dentist = dentistService.getDentistByRegistration(reg).orElseThrow();
        return ResponseEntity.ok(dentistMapper.toResponseDTO(dentist));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DentistResponseDTO> updateDentist(@PathVariable Integer id, @Valid @RequestBody DentistRequestDTO dto) {
        logger.debug("Request recibido - PUT /dentists/{id}");
        Dentist dentist = dentistMapper.toEntity(dto);
        dentist.setId(id);
        Dentist updated = dentistService.updateDentist(dentist);
        return ResponseEntity.ok(dentistMapper.toResponseDTO(updated));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<DentistResponseDTO> patchDentist(@PathVariable Integer id, @RequestBody DentistRequestDTO dto) {
        logger.debug("Request recibido - PATCH /dentists/{id}");
        Dentist partial = dentistMapper.toEntity(dto);
        Dentist patched = dentistService.patchDentist(id, partial);
        return ResponseEntity.ok(dentistMapper.toResponseDTO(patched));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDentist(@PathVariable Integer id) {
        logger.debug("Request recibido - DELETE /dentists/{id}");
        if(dentistService.deleteDentist(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
