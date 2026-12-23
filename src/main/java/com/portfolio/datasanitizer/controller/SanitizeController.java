package com.portfolio.datasanitizer.controller;

import com.portfolio.datasanitizer.dto.Request.EnderecoRequest;
import com.portfolio.datasanitizer.dto.Request.FeedbackRequest;
import com.portfolio.datasanitizer.dto.Request.LoteRequest;
import com.portfolio.datasanitizer.dto.Response.EnderecoResponse;
import com.portfolio.datasanitizer.dto.Response.FeedbackResponse;
import com.portfolio.datasanitizer.dto.Response.LoteResponse;
import com.portfolio.datasanitizer.service.AuditedSanitizationService;
import com.portfolio.datasanitizer.service.EnderecoSanitizerService;
import com.portfolio.datasanitizer.service.FeedbackAnalyzerService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sanitize")
public class SanitizeController {

    private static final String LATENCY_HEADER = "X-Latency-Ms";

    private final AuditedSanitizationService service;

    public SanitizeController(AuditedSanitizationService service) {
        this.service = service;
    }

    @PostMapping("/endereco")
    @Operation(summary = "Padroniza um endereço digitado em texto livre")
    public ResponseEntity<EnderecoResponse> address(@Valid @RequestBody EnderecoRequest request) {
        return comLatencia(service.sanitizeAddress(request.rawText()));
    }

    @PostMapping("/feedback")
    @Operation(summary = "Classifica um relato ou log de erro informal")
    public ResponseEntity<FeedbackResponse> feedback(@Valid @RequestBody FeedbackRequest request) {
        return comLatencia(service.analyzeFeedback(request.rawText()));
    }

    @PostMapping("/lote")
    @Operation(summary = "Processa até 10 textos de uma vez",
            description = "Informe tipo (ENDERECO ou FEEDBACK) e a lista de textos.")
    public LoteResponse batch(@Valid @RequestBody LoteRequest request) {
        return service.processBatch(request.tipo(), request.textos());
    }

    private <T> ResponseEntity<T> comLatencia(AuditedSanitizationService.Processed<T> processed) {
        return ResponseEntity.ok()
                .header(LATENCY_HEADER, String.valueOf(processed.latencyMs()))
                .body(processed.data());
    }

}
