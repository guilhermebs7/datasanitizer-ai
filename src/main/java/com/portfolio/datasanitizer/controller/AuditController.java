package com.portfolio.datasanitizer.controller;

import com.portfolio.datasanitizer.audit.Audit;
import com.portfolio.datasanitizer.audit.AuditStatus;
import com.portfolio.datasanitizer.dto.Response.AuditResponse;
import com.portfolio.datasanitizer.repository.AuditRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/audit")
@Tag(name = "Auditoria")
public class AuditController {


    @Autowired
    private  AuditRepository repository;

    @GetMapping
    @Operation(summary = "Histórico paginado das requisições processadas",
            description = "Use page, size e sort; filtre por status (SUCCESSO ou FRACASSADA) se quiser.")
    public Page<AuditResponse> list(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @RequestParam(required = false) AuditStatus status) {
        Page<Audit> page = status == null
                ? repository.findAll(pageable)
                : repository.findByStatus(status, pageable);
        return page.map(AuditResponse::from);
        //esse método devolve o histórico paginado, ordenado e com filtro opcional por status.
    }

}
