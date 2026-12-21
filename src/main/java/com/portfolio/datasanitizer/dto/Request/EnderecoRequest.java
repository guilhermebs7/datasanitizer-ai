package com.portfolio.datasanitizer.dto.Request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EnderecoRequest(
        @NotBlank(message = "rawText é obrigatorio")
        @Size(max = 500, message = "rawText deve ter no máximo 500 caracteres")
        String rawText                     //rawtex = texto bruto
) {
}
