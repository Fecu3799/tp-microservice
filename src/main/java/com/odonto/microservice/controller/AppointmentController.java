package com.odonto.microservice.controller;

import com.odonto.microservice.dto.appointment.AppointmentMapper;
import com.odonto.microservice.dto.appointment.AppointmentRequestDTO;
import com.odonto.microservice.dto.appointment.AppointmentResponseDTO;
import com.odonto.microservice.entity.Appointment;
import com.odonto.microservice.service.AppointmentService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {

    private static final Logger logger = LoggerFactory.getLogger(AppointmentController.class);

    private final AppointmentService appointmentService;
    private final AppointmentMapper appointmentMapper;

    public AppointmentController(AppointmentMapper appointmentMapper, AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
        this.appointmentMapper = appointmentMapper;
    }

    @PostMapping
    public ResponseEntity<AppointmentResponseDTO> createAppointment(@Valid @RequestBody AppointmentRequestDTO dto) {
        logger.debug("Request recibido - POST /appointments");
        Appointment appointment = appointmentMapper.toEntity(dto);
        Appointment created = appointmentService.createAppointment(appointment);
        return ResponseEntity.status(HttpStatus.CREATED).body(appointmentMapper.toResponseDTO(created));
    }
}
