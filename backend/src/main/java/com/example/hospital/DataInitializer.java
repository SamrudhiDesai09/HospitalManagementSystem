package com.example.hospital;

import com.example.hospital.model.User;
import com.example.hospital.repository.UserRepository;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer {

    private final UserRepository userRepository;

    public DataInitializer(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void initializeData() {
        userRepository.findByUsername("admin")
                .orElseGet(() -> userRepository.save(new User("admin", "admin", "admin@hospital.com", User.Role.ADMIN)));
    }
}
