package com.csc.ekyc.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class VerifyOtpResponseDto {
    @Schema(example = "true")
    private boolean verified;
    @Schema(example = "OTP_VERIFIED")
    private String status;
}
