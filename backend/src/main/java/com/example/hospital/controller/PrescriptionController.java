package com.example.hospital.controller;

import com.example.hospital.model.Prescription;
import com.example.hospital.model.User;
import com.example.hospital.model.Patient;
import com.example.hospital.model.Doctor;
import com.example.hospital.repository.AppointmentRepository;
import com.example.hospital.repository.DoctorRepository;
import com.example.hospital.repository.PatientRepository;
import com.example.hospital.repository.PrescriptionRepository;
import com.example.hospital.repository.UserRepository;
import com.example.hospital.security.AuthUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionController {

    private final PrescriptionRepository prescriptionRepository;
    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;

    public PrescriptionController(PrescriptionRepository prescriptionRepository, UserRepository userRepository, PatientRepository patientRepository, DoctorRepository doctorRepository, AppointmentRepository appointmentRepository) {
        this.prescriptionRepository = prescriptionRepository;
        this.userRepository = userRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @GetMapping
    public ResponseEntity<?> getPrescriptions(@RequestParam(required = false) Integer patientId,
                                              @RequestParam(required = false) Integer doctorId) {
        if (AuthUtil.isAdmin()) {
            List<Prescription> results;
            if (patientId != null) {
                results = prescriptionRepository.findByPatient_Id(patientId);
            } else if (doctorId != null) {
                results = prescriptionRepository.findByDoctor_Id(doctorId);
            } else {
                results = prescriptionRepository.findAll();
            }
            return ResponseEntity.ok(results);
        } else if (AuthUtil.isDoctor()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Use GET /api/prescriptions/my-prescriptions");
        } else if (AuthUtil.isPatient()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Use GET /api/prescriptions/my-prescriptions");
        }
        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }

    @GetMapping("/my-prescriptions")
    public List<Prescription> getMyPrescriptions() {
        if (AuthUtil.isPatient()) {
            Patient patient = getCurrentPatient();
            if (patient != null) {
                return prescriptionRepository.findByPatient_Id(patient.getId());
            }
        } else if (AuthUtil.isDoctor()) {
            Doctor doctor = getCurrentDoctor();
            if (doctor != null) {
                return prescriptionRepository.findByDoctor_Id(doctor.getId());
            }
        }
        return List.of();
    }

    @PostMapping
    public ResponseEntity<?> addPrescription(@RequestBody PrescriptionRequest request) {
        if (AuthUtil.isPatient()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Patients cannot add prescriptions.");
        }

        if (request.getPatientId() == null) {
            return ResponseEntity.badRequest().body("Patient is required.");
        }

        Optional<Patient> patient = patientRepository.findById(request.getPatientId());
        if (patient.isEmpty()) {
            return ResponseEntity.badRequest().body("Patient not found.");
        }

        Doctor doctor;
        if (AuthUtil.isDoctor()) {
            Doctor currentDoctor = getCurrentDoctor();
            if (currentDoctor == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Doctor profile not found.");
            }
            if (!appointmentRepository.existsByDoctor_IdAndPatient_Id(currentDoctor.getId(), patient.get().getId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Doctors can add prescriptions only for their assigned patients.");
            }
            doctor = currentDoctor;
        } else {
            if (request.getDoctorId() == null) {
                return ResponseEntity.badRequest().body("Doctor is required.");
            }
            Optional<Doctor> doctorOptional = doctorRepository.findById(request.getDoctorId());
            if (doctorOptional.isEmpty()) {
                return ResponseEntity.badRequest().body("Doctor not found.");
            }
            doctor = doctorOptional.get();
        }

        Prescription prescription = new Prescription();
        prescription.setPatient(patient.get());
        prescription.setDoctor(doctor);
        prescription.setMedicines(request.getMedicines());
        prescription.setNotes(request.getNotes());

        Prescription saved = prescriptionRepository.save(prescription);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getPrescription(@PathVariable Integer id) {
        Optional<Prescription> prescription = prescriptionRepository.findById(id);
        if (prescription.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        if (AuthUtil.isAdmin() || AuthUtil.isDoctor() || AuthUtil.isPatient()) {
            return ResponseEntity.ok(prescription.get());
        }
        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }

    private User getCurrentUser() {
        String username = AuthUtil.getCurrentUsername();
        if (username == null) {
            return null;
        }
        return userRepository.findByUsername(username).orElse(null);
    }

    private Patient getCurrentPatient() {
        User user = getCurrentUser();
        if (user == null) {
            return null;
        }
        return patientRepository.findByUserId(user.getId());
    }

    private Doctor getCurrentDoctor() {
        User user = getCurrentUser();
        if (user == null) {
            return null;
        }
        return doctorRepository.findByUserId(user.getId());
    }

    public static class PrescriptionRequest {
        private Integer patientId;
        private Integer doctorId;
        private String medicines;
        private String notes;

        public Integer getPatientId() {
            return patientId;
        }

        public void setPatientId(Integer patientId) {
            this.patientId = patientId;
        }

        public Integer getDoctorId() {
            return doctorId;
        }

        public void setDoctorId(Integer doctorId) {
            this.doctorId = doctorId;
        }

        public String getMedicines() {
            return medicines;
        }

        public void setMedicines(String medicines) {
            this.medicines = medicines;
        }

        public String getNotes() {
            return notes;
        }

        public void setNotes(String notes) {
            this.notes = notes;
        }
    }
}