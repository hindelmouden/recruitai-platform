package com.recruitment.user_service.dto;

import com.recruitment.user_service.model.Role;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UserDTO {
    private String id;
    private String username;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String city;
    private String linkedin;
    private String github;
    private String bio;
    private Role role;
    private Boolean active;
}