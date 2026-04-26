package com.example.hospital.repository;

import com.example.hospital.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Integer> {

    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.doctor.id = :doctorId AND a.appointmentDate = :date AND a.status = 'BOOKED'")
    int countByDoctor_IdAndAppointmentDate(@Param("doctorId") Integer doctorId, @Param("date") LocalDate date);

    List<Appointment> findByPatient_Id(Integer patientId);

    List<Appointment> findByDoctor_Id(Integer doctorId);

    boolean existsByDoctor_IdAndPatient_Id(Integer doctorId, Integer patientId);

    @Query("SELECT a FROM Appointment a WHERE a.appointmentDate = :date")
    List<Appointment> findByDate(@Param("date") LocalDate date);

    @Query("SELECT a FROM Appointment a WHERE a.status = :status")
    List<Appointment> findByStatus(@Param("status") Appointment.Status status);
}
