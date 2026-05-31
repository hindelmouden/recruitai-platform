package com.recruitment.cv_service.dto;

import com.recruitment.cv_service.model.CVStatus;
import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CVDTO {
    private String id;
    private String userId;
    private String fileName;
    private String fileUrl;
    private String extractedText;
    private CVStatus status;
    private LocalDateTime uploadedAt;
}