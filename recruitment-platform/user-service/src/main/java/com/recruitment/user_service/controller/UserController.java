package com.recruitment.user_service.controller;

import com.recruitment.user_service.dto.UserDTO;
import com.recruitment.user_service.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "User Management")
public class UserController {

    private final UserService userService;

    @GetMapping
    @Operation(summary = "Get all users")
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user by ID")
    public ResponseEntity<UserDTO> getUserById(@PathVariable String id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @PostMapping
    @Operation(summary = "Create a new user")
    public ResponseEntity<UserDTO> createUser(@RequestBody UserDTO dto) {
        return ResponseEntity.ok(userService.createUser(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update user")
    public ResponseEntity<UserDTO> updateUser(@PathVariable String id, @RequestBody UserDTO dto) {
        return ResponseEntity.ok(userService.updateUser(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete user")
    public ResponseEntity<Void> deleteUser(@PathVariable String id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
    

    @PutMapping("/{id}/activate")
    @Operation(summary = "Activer un utilisateur")
    public ResponseEntity<UserDTO> activateUser(@PathVariable String id) {
        return ResponseEntity.ok(userService.toggleUserStatus(id, true));
    }
    

    @PutMapping("/{id}/desactivate")
    @Operation(summary = "Désactiver un utilisateur")
    public ResponseEntity<UserDTO> desactivateUser(@PathVariable String id) {
        return ResponseEntity.ok(userService.toggleUserStatus(id, false));
    }
    
    @PutMapping("/{id}/role")
    @Operation(summary = "Changer le rôle d'un utilisateur")
    public ResponseEntity<UserDTO> updateRole(
            @PathVariable String id,
            @RequestBody UserDTO userDTO) {
        return ResponseEntity.ok(userService.updateRole(id, userDTO.getRole()));
    }
    
    
    @GetMapping("/stats")
    @Operation(summary = "Statistiques des utilisateurs")
    public ResponseEntity<Map<String, Object>> getUserStats() {
        return ResponseEntity.ok(userService.getUserStats());
    }
}
