package com.example.hospital.controller;

import com.example.hospital.model.Appointment;
import com.example.hospital.model.Doctor;
import com.example.hospital.model.Patient;
import com.example.hospital.model.User;
import com.example.hospital.repository.AppointmentRepository;
import com.example.hospital.repository.DoctorRepository;
import com.example.hospital.repository.PatientRepository;
import com.example.hospital.repository.UserRepository;
import com.example.hospital.security.AuthUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;

    public AppointmentController(AppointmentRepository appointmentRepository, PatientRepository patientRepository, DoctorRepository doctorRepository, UserRepository userRepository) {
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<?> getAppointments(@RequestParam(required = false) Integer patientId,
                                             @RequestParam(required = false) Integer doctorId,
                                             @RequestParam(required = false) String date,
                                             @RequestParam(required = false) String status) {
        // RBAC: Admins see all, Doctors see their appointments, Patients see their appointments
        if (AuthUtil.isAdmin()) {
            List<Appointment> results;
            if (patientId != null) {
                results = appointmentRepository.findByPatient_Id(patientId);
            } else if (doctorId != null) {
                results = appointmentRepository.findByDoctor_Id(doctorId);
            } else if (date != null) {
                results = appointmentRepository.findByDate(LocalDate.parse(date));
            } else if (status != null) {
                results = appointmentRepository.findByStatus(Appointment.Status.valueOf(status.toUpperCase()));
            } else {
                results = appointmentRepository.findAll();
            }
            return ResponseEntity.ok(results);
        } else if (AuthUtil.isDoctor()) {
            Doctor doctor = getCurrentDoctor();
            if (doctor == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Doctor profile not found.");
            }
            return ResponseEntity.ok(appointmentRepository.findByDoctor_Id(doctor.getId()));
        } else if (AuthUtil.isPatient()) {
            Patient patient = getCurrentPatient();
            if (patient == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Patient profile not found.");
            }
            return ResponseEntity.ok(appointmentRepository.findByPatient_Id(patient.getId()));
        }
        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }

    @GetMapping("/my-appointments")
    public List<Appointment> getMyAppointments() {
        if (AuthUtil.isPatient()) {
            Patient patient = getCurrentPatient();
            if (patient != null) {
                return appointmentRepository.findByPatient_Id(patient.getId());
            }
        } else if (AuthUtil.isDoctor()) {
            Doctor doctor = getCurrentDoctor();
            if (doctor != null) {
                return appointmentRepository.findByDoctor_Id(doctor.getId());
            }
        }
        return List.of();
    }

    @PostMapping
    public ResponseEntity<?> bookAppointment(@RequestBody AppointmentRequest request) {
        // RBAC: Patients and Admins can book appointments
        if (AuthUtil.isDoctor()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Doctors cannot book appointments.");
        }

        Patient patient;
        if (AuthUtil.isPatient()) {
            patient = getCurrentPatient();
            if (patient == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Patient profile not found.");
            }
        } else {
            if (request.getPatientId() == null) {
                return ResponseEntity.badRequest().body("patientId is required.");
            }
            Optional<Patient> patientOptional = patientRepository.findById(request.getPatientId());
            if (patientOptional.isEmpty()) {
                return ResponseEntity.badRequest().body("Patient not found.");
            }
            patient = patientOptional.get();
        }

        Optional<Doctor> doctor = doctorRepository.findById(request.getDoctorId());

        if (doctor.isEmpty()) {
            return ResponseEntity.badRequest().body("Doctor not found.");
        }
        if (!Boolean.TRUE.equals(doctor.get().getAvailability())) {
            return ResponseEntity.badRequest().body("Doctor is currently unavailable.");
        }

        LocalDate date;
        try {
            date = LocalDate.parse(request.getAppointmentDate());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Invalid appointment date format. Use YYYY-MM-DD.");
        }

        boolean available = appointmentRepository.countByDoctor_IdAndAppointmentDate(request.getDoctorId(), date) == 0;
        if (!available) {
            return ResponseEntity.badRequest().body("Doctor is already booked on that date.");
        }

        Appointment appointment = new Appointment(patient, doctor.get(), date, Appointment.Status.BOOKED);
        appointmentRepository.save(appointment);
        return ResponseEntity.ok("Appointment booked successfully.");
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> cancelAppointment(@PathVariable Integer id) {
        // RBAC: Patients can cancel their own, Doctors can cancel their appointments, Admins can cancel any
        Optional<Appointment> optionalAppointment = appointmentRepository.findById(id);
        if (optionalAppointment.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Appointment appointment = optionalAppointment.get();

        if (AuthUtil.isPatient()) {
            Patient patient = getCurrentPatient();
            if (patient == null || !appointment.getPatient().getId().equals(patient.getId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Patients can cancel only their own appointments.");
            }
        } else if (AuthUtil.isDoctor()) {
            Doctor doctor = getCurrentDoctor();
            if (doctor == null || !appointment.getDoctor().getId().equals(doctor.getId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Doctors can cancel only their assigned appointments.");
            }
        } else if (!AuthUtil.isAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        appointment.setStatus(Appointment.Status.CANCELLED);
        appointmentRepository.save(appointment);
        return ResponseEntity.ok("Appointment cancelled.");
    }

    @PutMapping("/{id}/reschedule")
    public ResponseEntity<?> rescheduleAppointment(@PathVariable Integer id, @RequestBody RescheduleRequest request) {
        // RBAC: Patients can reschedule their own, Admins can reschedule any
        if (AuthUtil.isDoctor()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Doctors cannot reschedule appointments.");
        }

        Optional<Appointment> optionalAppointment = appointmentRepository.findById(id);
        if (optionalAppointment.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Appointment appointment = optionalAppointment.get();

        if (AuthUtil.isPatient()) {
            Patient patient = getCurrentPatient();
            if (patient == null || !appointment.getPatient().getId().equals(patient.getId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Patients can reschedule only their own appointments.");
            }
        }

        LocalDate newDate = LocalDate.parse(request.getNewDate());
        boolean available = appointmentRepository.countByDoctor_IdAndAppointmentDate(appointment.getDoctor().getId(), newDate) == 0;
        if (!available) {
            return ResponseEntity.badRequest().body("Doctor is not available on the new date.");
        }
        appointment.setAppointmentDate(newDate);
        appointmentRepository.save(appointment);
        return ResponseEntity.ok("Appointment rescheduled.");
    }

    @PutMapping("/{id}/complete")
    public ResponseEntity<?> completeAppointment(@PathVariable Integer id) {
        // RBAC: Only Doctors can complete appointments, Admins can do it too
        if (AuthUtil.isPatient()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Patients cannot complete appointments.");
        }

        Optional<Appointment> optionalAppointment = appointmentRepository.findById(id);
        if (optionalAppointment.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Appointment appointment = optionalAppointment.get();

        if (AuthUtil.isDoctor()) {
            Doctor doctor = getCurrentDoctor();
            if (doctor == null || !appointment.getDoctor().getId().equals(doctor.getId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Doctors can complete only their assigned appointments.");
            }
        }

        appointment.setStatus(Appointment.Status.COMPLETED);
        appointmentRepository.save(appointment);
        return ResponseEntity.ok("Appointment completed.");
    }

    public static class AppointmentRequest {
        private Integer patientId;
        private Integer doctorId;
        private String appointmentDate;

        public Integer getPatientId() { return patientId; }
        public void setPatientId(Integer patientId) { this.patientId = patientId; }
        public Integer getDoctorId() { return doctorId; }
        public void setDoctorId(Integer doctorId) { this.doctorId = doctorId; }
        public String getAppointmentDate() { return appointmentDate; }
        public void setAppointmentDate(String appointmentDate) { this.appointmentDate = appointmentDate; }
    }

    public static class RescheduleRequest {
        private String newDate;

        public String getNewDate() { return newDate; }
        public void setNewDate(String newDate) { this.newDate = newDate; }
    }

    private Optional<User> getCurrentUser() {
        String username = AuthUtil.getCurrentUsername();
        if (username == null) {
            return Optional.empty();
        }
        return userRepository.findByUsername(username);
    }

    private Patient getCurrentPatient() {
        Optional<User> user = getCurrentUser();
        if (user.isEmpty()) {
            return null;
        }
        return patientRepository.findByUserId(user.get().getId());
    }

    private Doctor getCurrentDoctor() {
        Optional<User> user = getCurrentUser();
        if (user.isEmpty()) {
            return null;
        }
        return doctorRepository.findByUserId(user.get().getId());
    }
}
