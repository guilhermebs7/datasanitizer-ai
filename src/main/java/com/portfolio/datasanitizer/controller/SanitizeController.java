package com.portfolio.datasanitizer.controller;

import com.portfolio.datasanitizer.dto.Request.EnderecoRequest;
import com.portfolio.datasanitizer.dto.Request.FeedbackRequest;
import com.portfolio.datasanitizer.dto.Response.EnderecoResponse;
import com.portfolio.datasanitizer.dto.Response.FeedbackResponse;
import com.portfolio.datasanitizer.service.EnderecoSanitizerService;
import com.portfolio.datasanitizer.service.FeedbackAnalyzerService;
import org.springframework.web.bind.annotation.RequestBody;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sanitize")
public class SanitizeController {
    private final EnderecoSanitizerService enderecoService;
    private final FeedbackAnalyzerService feedbackService;

    public SanitizeController(EnderecoSanitizerService enderecoService,FeedbackAnalyzerService feedbackService){
        this.enderecoService= enderecoService;
        this.feedbackService = feedbackService;
    }
    @PostMapping("/endereco")
    public EnderecoResponse endereco(@Valid @RequestBody EnderecoRequest request){
        return enderecoService.sanitize(request.rawText());
    }

    @PostMapping("/feedback")
    public FeedbackResponse feedback(@Valid @RequestBody FeedbackRequest request){
        return feedbackService.analyze(request.rawText());
    }

}
