package com.recruitment.user_service.repository;

import com.recruitment.user_service.model.OtpCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OtpCodeRepository extends JpaRepository<OtpCode, String> {
    
    Optional<OtpCode> findTopByEmailAndUsedFalseOrderByCreatedAtDesc(String email);
    
    Optional<OtpCode> findByEmailAndCodeAndUsedFalse(String email, String code);
}