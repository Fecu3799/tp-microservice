package com.odonto.microservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "appointments")
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @JoinColumn(name = "patient_id", referencedColumnName = "id")
    @ManyToOne(cascade = CascadeType.ALL)
    private Patient patient;

    @JoinColumn(name = "dentist_id", referencedColumnName = "id")
    @ManyToOne(cascade = CascadeType.ALL)
    private Dentist dentist;

    @Column
    private LocalDate date;
}
