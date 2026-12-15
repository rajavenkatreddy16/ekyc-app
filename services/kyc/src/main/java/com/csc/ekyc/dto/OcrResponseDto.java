package com.csc.ekyc.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OcrResponseDto {
    @Schema(example = "LUCKY REDDY PRAYUKTHA")
    private String enteredName; // user-provided name from initiation
    @Schema(example = "RAJA VENKAT REDDY LUCKY REDDY")
    private String name; // OCR extracted name
    @Schema(example = "123456789")
    private String documentNumber;
    @Schema(example = "12-Jan-1995")
    private String dob;
}