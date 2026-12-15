package com.csc.ekyc.entity;

import com.csc.ekyc.model.DocumentType;
import com.csc.ekyc.model.VerificationStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "verification_request")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VerificationRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "verification_id", unique = true, nullable = false)
    private String verificationId;

    @Column(name = "full_name")
    private String fullName;

    @Column(name = "mobile_number")
    private String mobileNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "document_type")
    private DocumentType documentType;

    private String otp;

    @Column(name = "otp_expires_at")
    private LocalDateTime otpExpiresAt;

    @Column(name = "otp_verified")
    private Boolean otpVerified = false;

    @Column(name = "document_front_path")
    private String documentFrontPath;

    @Column(name = "document_back_path")
    private String documentBackPath;

    @Column(name = "ocr_name")
    private String ocrName;

    @Column(name = "ocr_document_number")
    private String ocrDocumentNumber;

    @Column(name = "ocr_dob")
    private String ocrDob;

    @Column(name = "name_match_score")
    private Integer nameMatchScore;

    @Column(name = "selfie_path")
    private String selfiePath;

    @Column(name = "face_match_score")
    private Integer faceMatchScore;

    @Column(name = "liveness_score")
    private Integer livenessScore;

    @Enumerated(EnumType.STRING)
    private VerificationStatus status;

    @CreationTimestamp
    @Column(name = "created_date", updatable = false)
    private LocalDateTime createdDate;

    @UpdateTimestamp
    @Column(name = "updated_date")
    private LocalDateTime updatedDate;
}
