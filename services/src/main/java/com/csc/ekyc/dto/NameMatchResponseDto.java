package com.csc.ekyc.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class NameMatchResponseDto {
    @Schema(example = "RAJA VENKAT REDDY LUCKY REDDY")
    private String enteredName;
    @Schema(example = "RAJA VENKAT REDDY LUCKY REDDY")
    private String documentName;
    @Schema(example = "123456789")
    private String documentNumber; // OCR extracted ID/number
    @Schema(example = "96")
    private int matchScore;
    @Schema(example = "true")
    private boolean matched;
}