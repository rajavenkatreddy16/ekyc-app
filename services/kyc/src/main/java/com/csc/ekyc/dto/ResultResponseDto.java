package com.csc.ekyc.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ResultResponseDto {
    @Schema(example = "VER-10001")
    private String verificationId;
    @Schema(example = "true")
    private boolean otpVerified;
    @Schema(example = "96")
    private int nameMatchScore;
    @Schema(example = "94")
    private int faceMatchScore;
    @Schema(example = "98")
    private int livenessScore;
    @Schema(example = "VERIFIED")
    private String status;
}
