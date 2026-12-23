package com.portfolio.datasanitizer.repository;

import com.portfolio.datasanitizer.audit.Audit;
import com.portfolio.datasanitizer.audit.AuditStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditRepository extends JpaRepository<Audit, Long> {     //o Pageable é  um filtro de navegação e tem 3 funcionalidades: 1.Qual página você quer? 2. Quantos itens cabe nessa página? e 3.Ordenação ex: ordenar pela data mais recente
    Page<Audit> findByStatus(AuditStatus status, Pageable pageable);   //o page retorna todas as informações dessa fatiação de dados. ex: 1. "Aqui estão seus 20 registros. A propósito, existem 500 registros aprovados no total, divididos em 25 páginas."

}
