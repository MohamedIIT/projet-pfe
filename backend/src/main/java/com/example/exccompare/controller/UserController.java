package com.example.exccompare.controller;

import com.example.exccompare.dto.UserResponse;
import com.example.exccompare.model.Role;
import com.example.exccompare.service.UserService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @PostMapping
    public ResponseEntity<UserResponse> createUser(@RequestBody UserCreateRequest request) {
        return ResponseEntity.ok(userService.createUser(
                request.getFirstname(),
                request.getLastname(),
                request.getEmail(),
                request.getPassword(),
                request.getRole()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long id,
            @RequestBody UserUpdateRequest request) {
        return ResponseEntity.ok(userService.updateUser(
                id,
                request.getFirstname(),
                request.getLastname(),
                request.getEmail(),
                request.getRole(),
                request.getPassword()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}

@Data
class UserCreateRequest {
    private String firstname;
    private String lastname;
    private String email;
    private String password;
    private Role role;
}

@Data
class UserUpdateRequest {
    private String firstname;
    private String lastname;
    private String email;
    private String password; // optional
    private Role role;
}
