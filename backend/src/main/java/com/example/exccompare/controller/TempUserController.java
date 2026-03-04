package com.example.exccompare.controller;

import com.example.exccompare.model.Role;
import com.example.exccompare.model.User;
import com.example.exccompare.repository.UserRepository;
import com.example.exccompare.config.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/temp-users")
@RequiredArgsConstructor
@SuppressWarnings("null")
public class TempUserController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @PostMapping("/add")
    public ResponseEntity<String> addUsers() {
        if (userRepository.findByEmail("admin@example.com").isEmpty()) {
            User admin = User.builder()
                    .firstname("Admin")
                    .lastname("User")
                    .email("admin@example.com")
                    .password(passwordEncoder.encode("password"))
                    .role(Role.ADMIN)
                    .build();
            userRepository.save(admin);
        }

        if (userRepository.findByEmail("po@example.com").isEmpty()) {
            User po = User.builder()
                    .firstname("PO")
                    .lastname("User")
                    .email("po@example.com")
                    .password(passwordEncoder.encode("password"))
                    .role(Role.PRODUCT_OWNER)
                    .build();
            userRepository.save(po);
        }

        return ResponseEntity.ok("Users added");
    }

    @GetMapping("/admin-token")
    public ResponseEntity<Map<String, String>> getAdminToken() {
        User admin = userRepository.findByEmail("admin@example.com")
                .orElseThrow(() -> new RuntimeException("Admin not found. Call /add first."));
        String token = jwtService.generateToken(admin);

        Map<String, String> response = new HashMap<>();
        response.put("token", token);
        return ResponseEntity.ok(response);
    }
}
