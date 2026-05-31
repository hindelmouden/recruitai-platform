package com.recruitment.user_service.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class VerifyOtpRequest {
    private String email;
    private String code;
}