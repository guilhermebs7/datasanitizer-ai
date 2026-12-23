package com.portfolio.datasanitizer.dto.Response;

import com.portfolio.datasanitizer.audit.AuditStatus;
import com.portfolio.datasanitizer.audit.TipoOperacao;

import java.util.List;

public record LoteResponse(
        TipoOperacao tipo, int total, int sucessos, List<Item> resultados
) {
    public record Item(int indice, AuditStatus status, Object resultado, String erro) {
    }
}
