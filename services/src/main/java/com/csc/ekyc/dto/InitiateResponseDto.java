package com.csc.ekyc.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class InitiateResponseDto {

    @Schema(example = "VER-10001")
    private String verificationId;

    @Schema(example = "INITIATED")
    private String status;

    @Schema(example = "OTP generated successfully")
    private String message;
}
