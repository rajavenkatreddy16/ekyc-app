package com.csc.ekyc.controller;

import com.csc.ekyc.dto.*;
import com.csc.ekyc.service.VerificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "Verification", description = "APIs for eKYC verification flow")
@RestController
@RequestMapping("/api/v1/verification")
public class VerificationController {

    private final VerificationService service;

    public VerificationController(VerificationService service) {
        this.service = service;
    }

    @Operation(summary = "Initiate verification")
    @PostMapping("/initiate")
    public ResponseEntity<ApiResponse<InitiateResponseDto>> initiate(@Valid @RequestBody InitiateRequestDto request) {
        InitiateResponseDto dto = service.initiateVerification(request);
        return ResponseEntity.ok(new ApiResponse<>(200, "Success", dto));
    }

    @Operation(summary = "Send OTP (demo)")
    @PostMapping("/send-otp")
    public ResponseEntity<ApiResponse<OtpResponseDto>> sendOtp(@Valid @RequestBody OtpRequestDto request) {
        OtpResponseDto dto = service.sendOtp(request);
        return ResponseEntity.ok(new ApiResponse<>(200, "OTP sent", dto));
    }

    @Operation(summary = "Verify OTP")
    @PostMapping("/verify-otp")
    public ResponseEntity<ApiResponse<VerifyOtpResponseDto>> verifyOtp(@Valid @RequestBody VerifyOtpRequestDto request) {
        VerifyOtpResponseDto dto = service.verifyOtp(request);
        return ResponseEntity.ok(new ApiResponse<>(200, "OTP verification", dto));
    }

    @Operation(summary = "Upload document front image")
    @PostMapping(value = "/document/front", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<UploadResponseDto>> uploadDocumentFront(@RequestParam String verificationId,
                                                                              @RequestPart MultipartFile documentFrontImage) {
        UploadResponseDto dto = service.uploadDocumentFront(verificationId, documentFrontImage);
        return ResponseEntity.ok(new ApiResponse<>(200, "Uploaded", dto));
    }

    @Operation(summary = "Upload document back image")
    @PostMapping(value = "/document/back", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<UploadResponseDto>> uploadDocumentBack(@RequestParam String verificationId,
                                                                             @RequestPart MultipartFile documentBackImage) {
        UploadResponseDto dto = service.uploadDocumentBack(verificationId, documentBackImage);
        return ResponseEntity.ok(new ApiResponse<>(200, "Uploaded", dto));
    }

    @Operation(summary = "Process OCR")
    @PostMapping("/ocr/process")
    public ResponseEntity<ApiResponse<OcrResponseDto>> processOcr(@Valid @RequestBody OtpRequestDto request) {
        OcrResponseDto dto = service.processOcr(request);
        return ResponseEntity.ok(new ApiResponse<>(200, "OCR processed", dto));
    }

    @Operation(summary = "Name match")
    @PostMapping("/name-match")
    public ResponseEntity<ApiResponse<NameMatchResponseDto>> nameMatch(@Valid @RequestBody OtpRequestDto request) {
        NameMatchResponseDto dto = service.nameMatch(request);
        return ResponseEntity.ok(new ApiResponse<>(200, "Name matched", dto));
    }

    @Operation(summary = "Upload selfie image")
    @PostMapping(value = "/selfie", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<UploadResponseDto>> uploadSelfie(@RequestParam String verificationId,
                                                                       @RequestPart MultipartFile selfieImage) {
        UploadResponseDto dto = service.uploadSelfie(verificationId, selfieImage);
        return ResponseEntity.ok(new ApiResponse<>(200, "Uploaded", dto));
    }

    @Operation(summary = "Face match")
    @PostMapping("/face-match")
    public ResponseEntity<ApiResponse<FaceMatchResponseDto>> faceMatch(@Valid @RequestBody OtpRequestDto request) {
        FaceMatchResponseDto dto = service.faceMatch(request);
        return ResponseEntity.ok(new ApiResponse<>(200, "Face match", dto));
    }

    @Operation(summary = "Get verification result")
    @GetMapping("/result/{verificationId}")
    public ResponseEntity<ApiResponse<ResultResponseDto>> getResult(@PathVariable String verificationId) {
        ResultResponseDto dto = service.getResult(verificationId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Result", dto));
    }
}