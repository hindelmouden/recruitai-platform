package com.recruitment.cv_service.controller;

import com.recruitment.cv_service.dto.CVDTO;
import com.recruitment.cv_service.service.CVService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@RestController
@RequestMapping("/api/cvs")
@RequiredArgsConstructor
@Tag(name = "CV Management")
public class CVController {

    private final CVService cvService;

    @PostMapping(value = "/upload/{userId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a CV for a user")
    public ResponseEntity<CVDTO> uploadCV(
            @PathVariable String userId,
            @RequestParam("file") MultipartFile file) throws Exception {
        return ResponseEntity.ok(cvService.uploadCV(userId, file));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get all CVs for a user")
    public ResponseEntity<List<CVDTO>> getCVsByUserId(@PathVariable String userId) {
        return ResponseEntity.ok(cvService.getCVsByUserId(userId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get CV by ID")
    public ResponseEntity<CVDTO> getCVById(@PathVariable String id) {
        return ResponseEntity.ok(cvService.getCVById(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete CV")
    public ResponseEntity<Void> deleteCV(@PathVariable String id) {
        cvService.deleteCV(id);
        return ResponseEntity.noContent().build();
    }
}