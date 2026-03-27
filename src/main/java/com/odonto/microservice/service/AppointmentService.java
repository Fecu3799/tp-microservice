package com.odonto.microservice.service;

import com.odonto.microservice.entity.Appointment;
import com.odonto.microservice.repository.AppointmentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class AppointmentService {

    private static final Logger logger = LoggerFactory.getLogger(AppointmentService.class);
    private final AppointmentRepository appointmentRepository;

    public AppointmentService(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    public Appointment createAppointment(Appointment appointment) {
        if(appointmentRepository.findById(appointment.getId()).isPresent()) {
            logger.error("El turno (ID: {}) ya existe", appointment.getId());
        }
        Appointment appoint = appointmentRepository.save(appointment);
        logger.info("Turno (ID: {}) creado con éxito", appoint.getId());
        return appoint;
    }

}
