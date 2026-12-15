package com.csc.ekyc.dto;

import com.csc.ekyc.model.DocumentType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class InitiateRequestDto {

    @Schema(example = "RAJA VENKAT REDDY LUCKY REDDY")
    @NotBlank
    private String fullName;

    @Schema(example = "7799215567")
    @NotBlank
    @Pattern(regexp = "^\\d{10}$", message = "Mobile number must be 10 digits")
    private String mobileNumber;

    @Schema(example = "AADHAAR")
    @NotNull
    private DocumentType documentType;
}
