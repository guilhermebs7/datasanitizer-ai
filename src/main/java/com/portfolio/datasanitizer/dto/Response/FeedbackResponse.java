package com.portfolio.datasanitizer.dto.Response;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.portfolio.datasanitizer.dto.Categoria;
import com.portfolio.datasanitizer.dto.Sentimento;

public record FeedbackResponse (
        Categoria categoria,
        Sentimento sentimento,
        @JsonPropertyDescription("Inteiro de 1 (baixa) a 5 (crítica)")
        Integer urgencia,
        @JsonPropertyDescription("Resumo objetivo de UMA frase para a equipe de suporte")
        String resumoTecnico,
        @JsonPropertyDescription("Código de erro citado no texto, ou null se não houver")
        String codigoErroIdentificado
        ){
}
