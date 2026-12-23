package com.portfolio.datasanitizer.service;

import com.portfolio.datasanitizer.audit.Audit;
import com.portfolio.datasanitizer.audit.AuditStatus;
import com.portfolio.datasanitizer.audit.TipoOperacao;
import com.portfolio.datasanitizer.dto.ConfiancaExtracao;
import com.portfolio.datasanitizer.dto.Response.EnderecoResponse;
import com.portfolio.datasanitizer.dto.Response.LoteResponse;
import com.portfolio.datasanitizer.exception.LlmUnavailableException;
import com.portfolio.datasanitizer.repository.AuditRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuditedSanitizationServiceTest {

    @Mock
    EnderecoSanitizerService enderecoService;
    @Mock
    FeedbackAnalyzerService feedbackService;
    @Mock
    AuditRepository repository;

    AuditedSanitizationService service;
    
    private final EnderecoResponse endereco = new EnderecoResponse("Rua da Aurora", "100", null,
            "Boa Vista", "Recife", "PE", null, null, ConfiancaExtracao.ALTA);
    @BeforeEach
    void setUp() {
        service = new AuditedSanitizationService(enderecoService, feedbackService, repository,
                JsonMapper.builder().build(), "modelo-teste");
    }
    @Test
    @DisplayName("grava auditoria SUCCESS com JSON, modelo e latência")
    void gravaAuditoriaDeSucesso() {
        when(enderecoService.sanitize("rua da aurora 100")).thenReturn(endereco);

        var processado = service.sanitizeAddress("rua da aurora 100");

        assertThat(processado.data()).isEqualTo(endereco);
        assertThat(processado.latencyMs()).isGreaterThanOrEqualTo(0);

        ArgumentCaptor<Audit> captor = ArgumentCaptor.forClass(Audit.class);
        verify(repository).save(captor.capture());
        Audit salvo = captor.getValue();
        assertThat(salvo.getStatus()).isEqualTo(AuditStatus.SUCESSO);
        assertThat(salvo.getTipo()).isEqualTo(TipoOperacao.ENDERECO);
        assertThat(salvo.getTextoOriginal()).isEqualTo("rua da aurora 100");
        assertThat(salvo.getModelo()).isEqualTo("modelo-teste");
        assertThat(salvo.getJsonGerado()).contains("Rua da Aurora");
        assertThat(salvo.getMensagemErro()).isNull();
    }
    @Test
    @DisplayName("grava auditoria FAILED e relança a exceção")
    void gravaAuditoriaDeFalha() {
        when(enderecoService.sanitize("x")).thenThrow(new LlmUnavailableException("fora do ar", null));

        assertThatThrownBy(() -> service.sanitizeAddress("x")).isInstanceOf(LlmUnavailableException.class);

        ArgumentCaptor<Audit> captor = ArgumentCaptor.forClass(Audit.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(AuditStatus.FRACASSADA);
        assertThat(captor.getValue().getJsonGerado()).isNull();
        assertThat(captor.getValue().getMensagemErro()).isEqualTo("fora do ar");
    }
    @Test
    @DisplayName("lote: falha em um item não derruba os demais")
    void loteComFalhaParcial() {
        when(enderecoService.sanitize("ok")).thenReturn(endereco);
        when(enderecoService.sanitize("falha")).thenThrow(new LlmUnavailableException("fora do ar", null));

        LoteResponse resposta = service.processBatch(TipoOperacao.ENDERECO, List.of("ok", "falha"));

        assertThat(resposta.total()).isEqualTo(2);
        assertThat(resposta.sucessos()).isEqualTo(1);
        assertThat(resposta.resultados().get(0).status()).isEqualTo(AuditStatus.SUCESSO);
        assertThat(resposta.resultados().get(1).status()).isEqualTo(AuditStatus.FRACASSADA);
        assertThat(resposta.resultados().get(1).erro()).isEqualTo("fora do ar");
        verify(repository, times(2)).save(any(Audit.class));
    }
}



