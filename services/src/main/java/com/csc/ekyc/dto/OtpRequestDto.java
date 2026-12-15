package com.csc.ekyc.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class OtpRequestDto {
    @Schema(example = "VER-10001")
    @NotBlank
    private String verificationId;
}
