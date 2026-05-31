package com.recruitment.user_service.service;

import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class KeycloakService {

    private final Keycloak keycloak;

    @Value("${keycloak.admin.realm}")
    private String realm;

    /**
     * Créer un utilisateur dans Keycloak
     */
    public String createUser(String username, String email, String firstName, 
                              String lastName, String password, String role) {
        
        UsersResource usersResource = keycloak.realm(realm).users();
        
        // Préparer l'utilisateur
        UserRepresentation user = new UserRepresentation();
        user.setUsername(username);
        user.setEmail(email);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEnabled(false); // ⚠️ Désactivé jusqu'à vérification OTP
        user.setEmailVerified(false);
        
        // Créer l'utilisateur
        Response response = usersResource.create(user);
        
        if (response.getStatus() != 201) {
            log.error("Erreur création Keycloak : status {}", response.getStatus());
            String errorMessage = "Erreur création utilisateur";
            if (response.getStatus() == 409) {
                errorMessage = "Cet email est déjà utilisé";
            }
            throw new RuntimeException(errorMessage);
        }
        
        // Récupérer l'ID
        String userId = response.getLocation().getPath()
                .replaceAll(".*/([^/]+)$", "$1");
        
        log.info("Utilisateur Keycloak créé : {}", userId);
        
        // Définir le mot de passe
        setPassword(userId, password);
        
        // Assigner le rôle
        assignRole(userId, role);
        
        return userId;
    }
    
    /**
     * Activer un utilisateur (après vérification OTP)
     */
    public void enableUser(String userId) {
        try {
            UserResource userResource = keycloak.realm(realm).users().get(userId);
            UserRepresentation user = userResource.toRepresentation();
            user.setEnabled(true);
            user.setEmailVerified(true);
            userResource.update(user);
            log.info("Utilisateur activé dans Keycloak : {}", userId);
        } catch (jakarta.ws.rs.NotFoundException e) {
            log.warn("Utilisateur introuvable dans Keycloak : {}", userId);
            // Ne pas lancer d'exception, juste loguer
        } catch (Exception e) {
            log.error("Erreur activation Keycloak : {}", e.getMessage());
            // Ne pas lancer d'exception, juste loguer
        }
    }
    
    /**
     * Définir le mot de passe
     */
    private void setPassword(String userId, String password) {
        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(password);
        credential.setTemporary(false);
        
        keycloak.realm(realm).users().get(userId).resetPassword(credential);
        log.info("Mot de passe défini pour : {}", userId);
    }
    
    /**
     * Assigner un rôle
     */
    private void assignRole(String userId, String roleName) {
        try {
            RealmResource realmResource = keycloak.realm(realm);
            RoleRepresentation role = realmResource.roles().get(roleName).toRepresentation();
            
            realmResource.users().get(userId).roles().realmLevel()
                    .add(Collections.singletonList(role));
            
            log.info("Rôle {} assigné à {}", roleName, userId);
        } catch (Exception e) {
            log.error("Erreur assignation rôle: {}", e.getMessage());
        }
    }
    
    /**
     * Supprimer un utilisateur (en cas d'échec)
     */
    public void deleteUser(String userId) {
        try {
            keycloak.realm(realm).users().get(userId).remove();
            log.info("Utilisateur Keycloak supprimé : {}", userId);
        } catch (Exception e) {
            log.error("Erreur suppression: {}", e.getMessage());
        }
    }
}