package com.csc.ekyc.model;

public enum VerificationStatus {
    INITIATED,
    OTP_GENERATED,
    OTP_VERIFIED,
    DOCUMENT_UPLOADED,
    OCR_COMPLETED,
    NAME_MATCHED,
    SELFIE_UPLOADED,
    FACE_VERIFIED,
    VERIFIED,
    REJECTED
}
