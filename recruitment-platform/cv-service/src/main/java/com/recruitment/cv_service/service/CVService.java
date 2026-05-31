package com.recruitment.cv_service.service;

import com.recruitment.cv_service.dto.CVDTO;
import com.recruitment.cv_service.kafka.CVEventProducer;
import com.recruitment.cv_service.model.CV;
import com.recruitment.cv_service.model.CVStatus;
import com.recruitment.cv_service.repository.CVRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;
import org.apache.pdfbox.Loader;

@Service
@RequiredArgsConstructor
@Slf4j
public class CVService {

    private final CVRepository cvRepository;
    private final MinioService minioService;
    private final CVEventProducer cvEventProducer;

    public CVDTO uploadCV(String userId, MultipartFile file) throws Exception {
        // 1. Upload vers MinIO
        String fileName = minioService.uploadFile(file);
        String fileUrl = minioService.getFileUrl(fileName);

        // 2. Extraire le texte du PDF
        String extractedText = extractTextFromPDF(file);

        // 3. Sauvegarder dans PostgreSQL
        CV cv = CV.builder()
                .userId(userId)
                .fileName(fileName)
                .fileUrl(fileUrl)
                .extractedText(extractedText)
                .status(CVStatus.PARSED)
                .build();

        CV saved = cvRepository.save(cv);

        // 4. Envoyer événement Kafka
        cvEventProducer.sendCVUploadedEvent(saved);
        cvEventProducer.sendCVParsedEvent(saved);

        log.info("CV uploaded and parsed for user: {}", userId);
        return toDTO(saved);
    }

    public List<CVDTO> getCVsByUserId(String userId) {
        return cvRepository.findByUserId(userId)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public CVDTO getCVById(String id) {
        CV cv = cvRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("CV not found: " + id));
        return toDTO(cv);
    }

    public void deleteCV(String id) {
        cvRepository.deleteById(id);
    }

    private String extractTextFromPDF(MultipartFile file) {
        try {
            PDDocument document = Loader.loadPDF(file.getBytes());
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            document.close();
            return text;
        } catch (IOException e) {
            log.error("Error extracting text from PDF: {}", e.getMessage());
            return "";
        }
    }

    private CVDTO toDTO(CV cv) {
        return CVDTO.builder()
                .id(cv.getId())
                .userId(cv.getUserId())
                .fileName(cv.getFileName())
                .fileUrl(cv.getFileUrl())
                .extractedText(cv.getExtractedText())
                .status(cv.getStatus())
                .uploadedAt(cv.getUploadedAt())
                .build();
    }
}