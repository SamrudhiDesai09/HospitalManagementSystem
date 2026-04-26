package com.example.hospital.controller;

import com.example.hospital.model.Patient;
import com.example.hospital.model.User;
import com.example.hospital.repository.PatientRepository;
import com.example.hospital.repository.UserRepository;
import com.example.hospital.security.AuthUtil;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    private final PatientRepository patientRepository;
    private final UserRepository userRepository;

    public PatientController(PatientRepository patientRepository, UserRepository userRepository) {
        this.patientRepository = patientRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<Patient> getPatients() {
        // Only admins can view all patients
        if (!AuthUtil.isAdmin()) {
            return List.of(); // Patients/Doctors see empty list
        }
        return patientRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Patient> getPatient(@PathVariable Integer id) {
        // Patients can only view their own data, admins can view all
        if (AuthUtil.isPatient()) {
            // For now, patients can request their ID if found
            // In future, link User → Patient by ID in database
            Optional<Patient> patient = patientRepository.findById(id);
            return patient.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
        } else if (AuthUtil.isAdmin()) {
            Optional<Patient> patient = patientRepository.findById(id);
            return patient.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
        }
        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }

    @GetMapping("/me")
    public ResponseEntity<?> getMyPatientProfile() {
        if (!AuthUtil.isPatient()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Only patients can access this endpoint.");
        }

        String username = AuthUtil.getCurrentUsername();
        Optional<User> user = userRepository.findByUsername(username);
        if (user.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not found.");
        }

        Patient patient = patientRepository.findByUserId(user.get().getId());
        if (patient == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(patient);
    }

    @PostMapping
    public ResponseEntity<?> addPatient(@RequestBody Patient patient) {
        // Only admins can add patients
        if (!AuthUtil.isAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Only admins can add patients.");
        }
        Patient saved = patientRepository.save(patient);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updatePatient(@PathVariable Integer id, @RequestBody Patient patientDetails) {
        // Patients can only update their own, admins can update all
        if (AuthUtil.isPatient()) {
            // Patients cannot edit any patient data through this endpoint
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Patients cannot edit patient records.");
        } else if (!AuthUtil.isAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Only admins can update patients.");
        }

        Optional<Patient> optionalPatient = patientRepository.findById(id);
        if (optionalPatient.isPresent()) {
            Patient patient = optionalPatient.get();
            patient.setName(patientDetails.getName());
            patient.setAge(patientDetails.getAge());
            patient.setGender(patientDetails.getGender());
            patient.setContact(patientDetails.getContact());
            patient.setAddress(patientDetails.getAddress());
            Patient updated = patientRepository.save(patient);
            return ResponseEntity.ok(updated);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePatient(@PathVariable Integer id) {
        // Only admins can delete patients
        if (!AuthUtil.isAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Only admins can delete patients.");
        }

        if (patientRepository.existsById(id)) {
            try {
                patientRepository.deleteById(id);
                return ResponseEntity.noContent().build();
            } catch (DataIntegrityViolationException ex) {
                return ResponseEntity.badRequest().body("Cannot delete patient with existing appointments/prescriptions.");
            }
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/search")
    public List<Patient> searchPatients(@RequestParam String query) {
        // Only admins can search all patients
        if (!AuthUtil.isAdmin()) {
            return List.of();
        }
        return patientRepository.searchByNameOrId(query, query);
    }
}
