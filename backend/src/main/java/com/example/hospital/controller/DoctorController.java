package com.example.hospital.controller;

import com.example.hospital.model.Doctor;
import com.example.hospital.model.User;
import com.example.hospital.repository.DoctorRepository;
import com.example.hospital.repository.UserRepository;
import com.example.hospital.security.AuthUtil;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;

    public DoctorController(DoctorRepository doctorRepository, UserRepository userRepository) {
        this.doctorRepository = doctorRepository;
        this.userRepository = userRepository;
    }

    // All authenticated users can view doctors
    @GetMapping
    public List<Doctor> getDoctors(@RequestParam(required = false) String specialization) {
        if (specialization != null) {
            return doctorRepository.findBySpecialization(specialization);
        }
        return doctorRepository.findAll();
    }

    // All authenticated users can view a specific doctor
    @GetMapping("/{id}")
    public ResponseEntity<Doctor> getDoctor(@PathVariable Integer id) {
        Optional<Doctor> doctor = doctorRepository.findById(id);
        return doctor.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/me")
    public ResponseEntity<?> getMyDoctorProfile() {
        if (!AuthUtil.isDoctor()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Only doctors can access this endpoint.");
        }

        String username = AuthUtil.getCurrentUsername();
        Optional<User> user = userRepository.findByUsername(username);
        if (user.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not found.");
        }

        Doctor doctor = doctorRepository.findByUserId(user.get().getId());
        if (doctor == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(doctor);
    }

    // Only admins can add doctors
    @PostMapping
    public ResponseEntity<?> addDoctor(@RequestBody Doctor doctor) {
        if (!AuthUtil.isAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Only admins can add doctors.");
        }
        Doctor saved = doctorRepository.save(doctor);
        return ResponseEntity.ok(saved);
    }

    // Only admins can update doctors
    @PutMapping("/{id}")
    public ResponseEntity<?> updateDoctor(@PathVariable Integer id, @RequestBody Doctor doctorDetails) {
        if (!AuthUtil.isAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Only admins can update doctors.");
        }
        Optional<Doctor> optionalDoctor = doctorRepository.findById(id);
        if (optionalDoctor.isPresent()) {
            Doctor doctor = optionalDoctor.get();
            doctor.setName(doctorDetails.getName());
            doctor.setSpecialization(doctorDetails.getSpecialization());
            doctor.setAvailability(doctorDetails.getAvailability());
            Doctor updated = doctorRepository.save(doctor);
            return ResponseEntity.ok(updated);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // Only admins can delete doctors
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDoctor(@PathVariable Integer id) {
        if (!AuthUtil.isAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Only admins can delete doctors.");
        }
        if (doctorRepository.existsById(id)) {
            try {
                doctorRepository.deleteById(id);
                return ResponseEntity.noContent().build();
            } catch (DataIntegrityViolationException ex) {
                return ResponseEntity.badRequest().body("Cannot delete doctor with existing appointments/prescriptions.");
            }
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // All authenticated users can view available doctors
    @GetMapping("/available")
    public List<Doctor> getAvailableDoctors() {
        return doctorRepository.findAvailableDoctors();
    }
}
