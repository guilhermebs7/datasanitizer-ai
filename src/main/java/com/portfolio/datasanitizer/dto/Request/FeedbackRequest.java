package com.portfolio.datasanitizer.dto.Request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record FeedbackRequest(
        @NotBlank(message = "rawText é obrigatório")
        @Size(max = 2000, message = "rawText deve ter no máximo 2000 caracteres")
        String rawText
) {
}
