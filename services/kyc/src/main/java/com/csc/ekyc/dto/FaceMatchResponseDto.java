package com.csc.ekyc.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class FaceMatchResponseDto {
    @Schema(example = "94")
    private int faceMatchScore;
    @Schema(example = "98")
    private int livenessScore;
    @Schema(example = "true")
    private boolean verified;
}
