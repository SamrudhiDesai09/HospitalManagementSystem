package com.example.hospital.controller;

import com.example.hospital.model.User;
import com.example.hospital.model.Patient;
import com.example.hospital.model.Doctor;
import com.example.hospital.repository.DoctorRepository;
import com.example.hospital.repository.PatientRepository;
import com.example.hospital.repository.UserRepository;
import com.example.hospital.security.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final JwtUtil jwtUtil;

    public AuthController(UserRepository userRepository, PatientRepository patientRepository, DoctorRepository doctorRepository, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            return ResponseEntity.badRequest().body("Username already exists.");
        }
        User.Role role;
        try {
            role = User.Role.valueOf(request.getRole().toUpperCase());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Invalid role.");
        }
        User user = new User(request.getUsername(), request.getPassword(), request.getEmail(), role);
        userRepository.save(user);

        if (role == User.Role.PATIENT) {
            Patient patient = new Patient(
                    valueOrDefault(request.getName(), request.getUsername()),
                    request.getAge() != null ? request.getAge() : 0,
                    valueOrDefault(request.getGender(), "Unknown"),
                    valueOrDefault(request.getContact(), request.getEmail()),
                    valueOrDefault(request.getAddress(), ""),
                    user.getId()
            );
            patientRepository.save(patient);
        } else if (role == User.Role.DOCTOR) {
            Doctor doctor = new Doctor(
                    valueOrDefault(request.getName(), request.getUsername()),
                    valueOrDefault(request.getSpecialization(), "General"),
                    request.getAvailability() != null ? request.getAvailability() : true,
                    user.getId()
            );
            doctorRepository.save(doctor);
        }

        return ResponseEntity.ok("User registered successfully.");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        Optional<User> user = userRepository.findByUsername(request.getUsername());
        if (user.isPresent() && request.getPassword().equals(user.get().getPassword())) {
            ensureRoleProfileExists(user.get());
            String token = jwtUtil.generateToken(user.get().getUsername(), user.get().getRole().name());
            return ResponseEntity.ok(new AuthResponse(token, user.get().getRole().name(), user.get().getUsername(), user.get().getId()));
        } else {
            return ResponseEntity.badRequest().body("Invalid credentials.");
        }
    }

    public static class RegisterRequest {
        private String username;
        private String password;
        private String email;
        private String role;
        private String name;
        private Integer age;
        private String gender;
        private String contact;
        private String address;
        private String specialization;
        private Boolean availability;

        // getters and setters
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public Integer getAge() { return age; }
        public void setAge(Integer age) { this.age = age; }
        public String getGender() { return gender; }
        public void setGender(String gender) { this.gender = gender; }
        public String getContact() { return contact; }
        public void setContact(String contact) { this.contact = contact; }
        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }
        public String getSpecialization() { return specialization; }
        public void setSpecialization(String specialization) { this.specialization = specialization; }
        public Boolean getAvailability() { return availability; }
        public void setAvailability(Boolean availability) { this.availability = availability; }
    }

    public static class LoginRequest {
        private String username;
        private String password;

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    public static class AuthResponse {
        private String token;
        private String role;
        private String username;
        private Integer userId;

        public AuthResponse(String token, String role, String username, Integer userId) {
            this.token = token;
            this.role = role;
            this.username = username;
            this.userId = userId;
        }

        public String getToken() { return token; }
        public String getRole() { return role; }
        public String getUsername() { return username; }
        public Integer getUserId() { return userId; }
    }

    private void ensureRoleProfileExists(User user) {
        if (user.getRole() == User.Role.PATIENT && patientRepository.findByUserId(user.getId()) == null) {
            patientRepository.save(new Patient(user.getUsername(), 0, "Unknown", user.getEmail(), "", user.getId()));
        }
        if (user.getRole() == User.Role.DOCTOR && doctorRepository.findByUserId(user.getId()) == null) {
            doctorRepository.save(new Doctor(user.getUsername(), "General", true, user.getId()));
        }
    }

    private String valueOrDefault(String value, String defaultValue) {
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        return value.trim();
    }
}