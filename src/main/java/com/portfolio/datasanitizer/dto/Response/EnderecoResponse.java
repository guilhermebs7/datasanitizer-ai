package com.portfolio.datasanitizer.dto.Response;

import com.portfolio.datasanitizer.dto.ConfiancaExtracao;

public record EnderecoResponse (
    String logradouro,
    String numero,
    String complemento,
    String bairro,
    String cidade,
    String uf,
    String cep,
    String pontoReferencia,
    ConfiancaExtracao confiancaExtracao
){}
