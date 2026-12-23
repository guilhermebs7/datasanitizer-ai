package com.portfolio.datasanitizer.dto.Request;

import com.portfolio.datasanitizer.audit.TipoOperacao;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record LoteRequest(
        @NotNull(message = "tipo é obrigatório (ENDERECO ou FEEDBACK)")
        TipoOperacao tipo,

        @NotEmpty(message = "textos não pode ser vazio")
        @Size(max = 10, message = "no máximo 10 textos por lote")
        List<@NotBlank(message = "texto não pode ser vazio") @Size(max = 2000, message = "texto muito longo") String> textos){

}

