package com.csc.ekyc.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OtpResponseDto {
    @Schema(description = "Always null. The OTP is delivered out of band, never in the API response.")
    private String otp;
    @Schema(example = "OTP generated")
    private String message;
}
