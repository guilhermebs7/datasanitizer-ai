package com.portfolio.datasanitizer.dto.Response;

import com.portfolio.datasanitizer.audit.Audit;
import com.portfolio.datasanitizer.audit.AuditStatus;
import com.portfolio.datasanitizer.audit.TipoOperacao;

import java.time.Instant;

public record AuditResponse(
        Long id,
        TipoOperacao tipo,
        String textoOriginal,
        String jsonGerado,
        long latencyMs,
        String modelo,
        AuditStatus status,
        String mensagemErro,
        Instant createdA
) {
    public static AuditResponse from(Audit r) {
        return new AuditResponse(r.getId(), r.getTipo(), r.getTextoOriginal(), r.getJsonGerado(),
                r.getLatencyMs(), r.getModelo(), r.getStatus(), r.getMensagemErro(), r.getCreatedAt());
    }
}
