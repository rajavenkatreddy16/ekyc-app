package com.csc.ekyc.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UploadResponseDto {
    @Schema(example = "true")
    private boolean success;
    @Schema(example = "document_front_uploaded")
    private String message;
}
