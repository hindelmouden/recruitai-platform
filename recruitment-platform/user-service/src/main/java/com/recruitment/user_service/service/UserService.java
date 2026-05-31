package com.recruitment.user_service.service;

import com.recruitment.user_service.dto.UserDTO;
import com.recruitment.user_service.kafka.UserEventProducer;
import com.recruitment.user_service.model.Role;
import com.recruitment.user_service.model.User;
import com.recruitment.user_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import java.time.LocalDateTime;
import lombok.extern.slf4j.Slf4j;
import java.util.HashMap;




@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserEventProducer userEventProducer;

    public List<UserDTO> getAllUsers() {
        return userRepository.findAll()
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public UserDTO createUser(UserDTO userDTO) {
        User user = new User();
        
        // Cas 1 : ID fourni (depuis Keycloak)
        // Cas 2 : Pas d'ID → générer UUID
        if (userDTO.getId() != null && !userDTO.getId().isEmpty()) {
            user.setId(userDTO.getId());
            log.info("Création avec ID fourni: {}", userDTO.getId());
        } else {
            String newId = UUID.randomUUID().toString();
            user.setId(newId);
            log.info("Création avec UUID généré: {}", newId);
        }
        
        user.setFirstName(userDTO.getFirstName());
        user.setLastName(userDTO.getLastName());
        user.setEmail(userDTO.getEmail());
        user.setPhone(userDTO.getPhone());
        user.setCity(userDTO.getCity());
        user.setRole(userDTO.getRole() != null ? userDTO.getRole() : Role.CANDIDATE);
        user.setActive(true);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        
        User saved = userRepository.save(user);
        log.info("Utilisateur créé avec succès: {}", saved.getId());
        return toDTO(saved);
    }

    public UserDTO updateUser(String userId, UserDTO userDTO) {
        User user = userRepository.findById(userId).orElse(null);
        
        if (user == null) {
            // L'utilisateur n'existe pas → on le crée
            log.info("Création d'un nouvel utilisateur: {}", userId);
            user = new User();
            user.setId(userId);
            user.setRole(Role.CANDIDATE);
            user.setActive(true);
            user.setCreatedAt(LocalDateTime.now());
            
            // Email obligatoire pour la création
            if (userDTO.getEmail() == null || userDTO.getEmail().isEmpty()) {
                throw new RuntimeException("Email requis pour créer un utilisateur");
            }
            if (userDTO.getFirstName() == null || userDTO.getFirstName().isEmpty()) {
                user.setFirstName("Utilisateur");
            }
            if (userDTO.getLastName() == null || userDTO.getLastName().isEmpty()) {
                user.setLastName(" ");
            }
        }
        
        // Mettre à jour les champs
        if (userDTO.getFirstName() != null) user.setFirstName(userDTO.getFirstName());
        if (userDTO.getLastName() != null) user.setLastName(userDTO.getLastName());
        if (userDTO.getEmail() != null) user.setEmail(userDTO.getEmail());
        if (userDTO.getPhone() != null) user.setPhone(userDTO.getPhone());
        if (userDTO.getCity() != null) user.setCity(userDTO.getCity());
        if (userDTO.getLinkedin() != null) user.setLinkedin(userDTO.getLinkedin());
        if (userDTO.getGithub() != null) user.setGithub(userDTO.getGithub());
        if (userDTO.getBio() != null) user.setBio(userDTO.getBio());
        if (userDTO.getUsername() != null) user.setUsername(userDTO.getUsername());
        
        user.setUpdatedAt(LocalDateTime.now());
        
        User saved = userRepository.save(user);
        log.info("Utilisateur sauvegardé: {}", saved.getId());
        
        return toDTO(saved);
    }
    
    private UserDTO toDTO(User user) {
        return UserDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .city(user.getCity())
                .linkedin(user.getLinkedin())
                .github(user.getGithub())
                .bio(user.getBio())
                .role(user.getRole())
                .active(user.isActive())
                .build();
    }

    public void deleteUser(String id) {
        userRepository.deleteById(id);
    }
    
    public UserDTO getUserById(String id) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            return null;
        }
        return toDTO(user);
    }
    
    private User toEntity(UserDTO dto) {
        return User.builder()
                .email(dto.getEmail()).firstName(dto.getFirstName())
                .lastName(dto.getLastName()).phone(dto.getPhone())
                .role(dto.getRole()).active(true)
                .build();
    }
    

public UserDTO toggleUserStatus(String id, boolean active) {
    User user = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
    user.setActive(active);
    user.setUpdatedAt(LocalDateTime.now());
    User saved = userRepository.save(user);
    log.info("Statut utilisateur {} : {}", id, active ? "actif" : "inactif");
    return toDTO(saved);
}


public UserDTO updateRole(String id, Role newRole) {
    User user = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
    user.setRole(newRole);
    user.setUpdatedAt(LocalDateTime.now());
    User saved = userRepository.save(user);
    log.info("Rôle modifié pour {} : {}", id, newRole);
    return toDTO(saved);
}

public Map<String, Object> getUserStats() {
    Map<String, Object> stats = new HashMap<>();
    List<User> allUsers = userRepository.findAll();
    
    stats.put("totalUsers", allUsers.size());
    stats.put("activeUsers", allUsers.stream().filter(User::isActive).count());
    stats.put("candidates", allUsers.stream().filter(u -> u.getRole() == Role.CANDIDATE).count());
    stats.put("recruiters", allUsers.stream().filter(u -> u.getRole() == Role.RECRUITER).count());
    stats.put("admins", allUsers.stream().filter(u -> u.getRole() == Role.ADMIN).count());
    
    // Derniers utilisateurs (top 5)
    List<UserDTO> recentUsers = allUsers.stream()
        .sorted((a, b) -> {
            if (a.getCreatedAt() == null) return 1;
            if (b.getCreatedAt() == null) return -1;
            return b.getCreatedAt().compareTo(a.getCreatedAt());
        })
        .limit(5)
        .map(this::toDTO)
        .collect(Collectors.toList());
    stats.put("recentUsers", recentUsers);
    
    return stats;
}
}
