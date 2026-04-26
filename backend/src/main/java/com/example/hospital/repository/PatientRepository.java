package com.example.hospital.repository;

import com.example.hospital.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PatientRepository extends JpaRepository<Patient, Integer> {

    @Query("SELECT p FROM Patient p WHERE p.name LIKE %:name% OR CAST(p.id AS string) LIKE %:id%")
    List<Patient> searchByNameOrId(@Param("name") String name, @Param("id") String id);

    Patient findByUserId(Integer userId);
}
