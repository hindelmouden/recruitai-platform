package com.recruitment.cv_service.repository;

import com.recruitment.cv_service.model.CV;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CVRepository extends JpaRepository<CV, String> {
    List<CV> findByUserId(String userId);
    boolean existsByUserIdAndFileName(String userId, String fileName);
}