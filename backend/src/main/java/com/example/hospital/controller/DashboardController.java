package com.example.hospital.controller;

import com.example.hospital.repository.AppointmentRepository;
import com.example.hospital.repository.DoctorRepository;
import com.example.hospital.repository.PatientRepository;
import com.example.hospital.repository.UserRepository;
import com.example.hospital.model.User;
import com.example.hospital.model.Doctor;
import com.example.hospital.model.Patient;
import com.example.hospital.security.AuthUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;

    public DashboardController(PatientRepository patientRepository, DoctorRepository doctorRepository, AppointmentRepository appointmentRepository, UserRepository userRepository) {
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
    }

    // Only admins can access admin dashboard
    @GetMapping("/admin")
    public ResponseEntity<?> getAdminDashboard() {
        if (!AuthUtil.isAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Only admins can access admin dashboard.");
        }
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalPatients", patientRepository.count());
        stats.put("totalDoctors", doctorRepository.count());
        stats.put("totalAppointments", appointmentRepository.count());
        stats.put("todayAppointments", appointmentRepository.findByDate(LocalDate.now()).size());
        return ResponseEntity.ok(stats);
    }

    // Only the specific doctor or admins can access doctor dashboard
    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<?> getDoctorDashboard(@PathVariable Integer doctorId) {
        if (!AuthUtil.isAdmin() && !AuthUtil.isDoctor()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Only doctors and admins can access doctor dashboard.");
        }
        Integer effectiveDoctorId = doctorId;
        if (AuthUtil.isDoctor()) {
            Doctor currentDoctor = getCurrentDoctor();
            if (currentDoctor == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Doctor profile not found.");
            }
            effectiveDoctorId = currentDoctor.getId();
        }
        Map<String, Object> stats = new HashMap<>();
        stats.put("todaySchedule", appointmentRepository.findByDoctor_Id(effectiveDoctorId).stream()
                .filter(a -> a.getAppointmentDate().equals(LocalDate.now())).toList());
        stats.put("upcomingAppointments", appointmentRepository.findByDoctor_Id(effectiveDoctorId).stream()
                .filter(a -> a.getAppointmentDate().isAfter(LocalDate.now())).toList());
        return ResponseEntity.ok(stats);
    }

    // Only the specific patient or admins can access patient dashboard
    @GetMapping("/patient/{patientId}")
    public ResponseEntity<?> getPatientDashboard(@PathVariable Integer patientId) {
        if (!AuthUtil.isAdmin() && !AuthUtil.isPatient()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Only patients and admins can access patient dashboard.");
        }
        Integer effectivePatientId = patientId;
        if (AuthUtil.isPatient()) {
            Patient currentPatient = getCurrentPatient();
            if (currentPatient == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Patient profile not found.");
            }
            effectivePatientId = currentPatient.getId();
        }
        Map<String, Object> stats = new HashMap<>();
        stats.put("myAppointments", appointmentRepository.findByPatient_Id(effectivePatientId));
        return ResponseEntity.ok(stats);
    }

    private User getCurrentUser() {
        String username = AuthUtil.getCurrentUsername();
        if (username == null) {
            return null;
        }
        return userRepository.findByUsername(username).orElse(null);
    }

    private Doctor getCurrentDoctor() {
        User user = getCurrentUser();
        if (user == null) {
            return null;
        }
        return doctorRepository.findByUserId(user.getId());
    }

    private Patient getCurrentPatient() {
        User user = getCurrentUser();
        if (user == null) {
            return null;
        }
        return patientRepository.findByUserId(user.getId());
    }
}
