package com.odonto.microservice.controller;

import com.odonto.microservice.dto.patient.PatientMapper;
import com.odonto.microservice.dto.patient.PatientRequestDTO;
import com.odonto.microservice.dto.patient.PatientResponseDTO;
import com.odonto.microservice.entity.Patient;
import com.odonto.microservice.service.PatientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/patients")
@Tag(name = "Pacientes", description = "ABM de pacientes de la clínica")
public class PatientController {

    private static final Logger logger = LoggerFactory.getLogger(PatientController.class);

    private final PatientService patientService;
    private final PatientMapper patientMapper;

    public PatientController(PatientService patientService, PatientMapper patientMapper) {
        this.patientService = patientService;
        this.patientMapper = patientMapper;
    }

    // -- ENDPOINTS --

    /**
     * Crea un nuevo paciente en el sistema.
     *
     * @param dto datos del paciente a crear
     * @return paciente creado con su ID asignado
     */
    @Operation(summary = "Crear paciente", description = "Registra un nuevo paciente en el sistema")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Paciente creado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "409", description = "Ya existe un paciente con ese DNI")
    })
    @PostMapping
    public ResponseEntity<PatientResponseDTO> createPatient(@Valid @RequestBody PatientRequestDTO dto) {
        logger.debug("Request recibido - POST /patients");
        Patient patient = patientMapper.toEntity(dto);
        Patient created = patientService.createPatient(patient);
        return ResponseEntity.status(HttpStatus.CREATED).body(patientMapper.toResponseDTO(created));
    }


    /**
     * Retorna la lista completa de pacientes registrados.
     *
     * @return lista de pacientes
     */
    @Operation(summary = "Listar pacientes", description = "Retorna todos los pacientes registrados")
    @ApiResponse(responseCode = "200", description = "Lista obtenida exitosamente")
    @GetMapping
    public ResponseEntity<List<PatientResponseDTO>> getPatients() {
        logger.debug("Request recibido - GET /patients");
        List<PatientResponseDTO> patients = patientService.getAllPatients().stream()
                .map(patientMapper::toResponseDTO)
                .toList();
        return ResponseEntity.ok(patients);
    }


    /**
     * Busca un paciente por su ID.
     *
     * @param id identificador del paciente
     * @return paciente encontrado
     */
    @Operation(summary = "Buscar por ID", description = "Retorna un paciente según su ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Paciente encontrado"),
            @ApiResponse(responseCode = "404", description = "Paciente no encontrado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<PatientResponseDTO> getPatientById(@PathVariable Integer id) {
        logger.debug("Request recibido - GET /patients/{id} - ID: {}", id);
        Patient patient = patientService.getPatientById(id).orElseThrow();
        return ResponseEntity.ok(patientMapper.toResponseDTO(patient));
    }


    /**
     * Busca un paciente por su número de DNI.
     *
     * @param cardId DNI del paciente
     * @return paciente encontrado
     */
    @Operation(summary = "Buscar por DNI", description = "Retorna un paciente según su número de DNI")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Paciente encontrado"),
            @ApiResponse(responseCode = "404", description = "Paciente no encontrado")
    })
    @GetMapping("/card/{cardId}")
    public ResponseEntity<PatientResponseDTO> getPatientByCardId(@PathVariable String cardId) {
        logger.debug("Request recibido - GET /patients/card/{cardId} - DNI: {}", cardId);
        Patient patient = patientService.getPatientByCardId(cardId).orElseThrow();
        return ResponseEntity.ok(patientMapper.toResponseDTO(patient));
    }


    /**
     * Actualiza completamente los datos de un paciente existente.
     *
     * @param id  identificador del paciente a actualizar
     * @param dto nuevos datos del paciente
     * @return paciente actualizado
     */
    @Operation(summary = "Actualizar paciente", description = "Reemplaza todos los datos de un paciente existente")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Paciente actualizado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "404", description = "Paciente no encontrado")
    })
    @PutMapping("/{id}")
    public ResponseEntity<PatientResponseDTO> updatePatient(@PathVariable Integer id, @Valid @RequestBody PatientRequestDTO dto) {
        logger.debug("Request recibido - PUT /patients/{id} - ID: {}", id);
        Patient patient = patientMapper.toEntity(dto);
        patient.setId(id);
        Patient updated = patientService.updatePatient(patient);
        return ResponseEntity.ok(patientMapper.toResponseDTO(updated));
    }


    /**
     * Actualiza parcialmente los datos de un paciente existente.
     * Solo se modifican los campos enviados en el body.
     *
     * @param id  identificador del paciente a modificar
     * @param dto campos a actualizar
     * @return paciente con los cambios aplicados
     */
    @Operation(summary = "Actualizar parcialmente", description = "Modifica solo los campos enviados del paciente")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Paciente actualizado exitosamente"),
            @ApiResponse(responseCode = "404", description = "Paciente no encontrado")
    })
    @PatchMapping("/{id}")
    public ResponseEntity<PatientResponseDTO> patchPatient(@PathVariable Integer id, @RequestBody PatientRequestDTO dto) {
        logger.debug("Request recibido - PATCH /patients/{id} - ID: {}", id);
        Patient partial = patientMapper.toEntity(dto);
        Patient patched = patientService.patchPatient(id, partial);
        return ResponseEntity.ok(patientMapper.toResponseDTO(patched));
    }


    /**
     * Elimina un paciente del sistema por su ID.
     *
     * @param id identificador del paciente a eliminar
     * @return 204 si fue eliminado, 404 si no existe
     */
    @Operation(summary = "Eliminar paciente", description = "Elimina un paciente del sistema según su ID")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Paciente eliminado exitosamente"),
            @ApiResponse(responseCode = "404", description = "Paciente no encontrado")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePatient(@PathVariable Integer id) {
        logger.debug("Request recibido - DELETE /patients/{id} - ID: {}", id);
        if (patientService.deletePatient(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
