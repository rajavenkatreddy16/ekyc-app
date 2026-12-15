package com.csc.ekyc.service;

import com.csc.ekyc.dto.*;
import org.springframework.web.multipart.MultipartFile;

public interface VerificationService {
    InitiateResponseDto initiateVerification(InitiateRequestDto request);
    OtpResponseDto sendOtp(OtpRequestDto request);
    VerifyOtpResponseDto verifyOtp(VerifyOtpRequestDto request);
    UploadResponseDto uploadDocumentFront(String verificationId, MultipartFile file);
    UploadResponseDto uploadDocumentBack(String verificationId, MultipartFile file);
    OcrResponseDto processOcr(OtpRequestDto request);
    NameMatchResponseDto nameMatch(OtpRequestDto request);
    UploadResponseDto uploadSelfie(String verificationId, MultipartFile file);
    FaceMatchResponseDto faceMatch(OtpRequestDto request);
    ResultResponseDto getResult(String verificationId);
}
