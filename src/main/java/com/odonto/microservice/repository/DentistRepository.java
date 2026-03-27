package com.odonto.microservice.repository;

import com.odonto.microservice.entity.Dentist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DentistRepository extends JpaRepository<Dentist,Integer> {

    Optional<Dentist> findByRegistration(String registration);
}
