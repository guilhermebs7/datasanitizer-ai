package com.portfolio.datasanitizer.service;

import com.portfolio.datasanitizer.dto.Categoria;
import com.portfolio.datasanitizer.dto.Response.FeedbackResponse;
import com.portfolio.datasanitizer.dto.Sentimento;
import com.portfolio.datasanitizer.exception.LlmUnavailableException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.stubbing.OngoingStubbing;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.client.ResourceAccessException;

import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FeedbackAnalyzerServiceTest {


    @Mock
    ChatClient.Builder builder;

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    ChatClient chatClient;

    FeedbackAnalyzerService service;

    @BeforeEach
    void setUp() {
        when(builder.defaultSystem(anyString())).thenReturn(builder);
        when(builder.build()).thenReturn(chatClient);
        service = new FeedbackAnalyzerService(builder);
    }
    @SuppressWarnings("unchecked")
    private OngoingStubbing<FeedbackResponse> llmRetorna() {
        return when(chatClient.prompt().user(any(Consumer.class)).call().entity(FeedbackResponse.class));
    }
    @Test
    @DisplayName("devolve a análise quando o LLM responde corretamente")
    void devolveAnalise() {
        llmRetorna().thenReturn(new FeedbackResponse(Categoria.PAGAMENTO, Sentimento.CRITICO, 5,
                "Pagamento de boleto falhou com erro 500 e o valor foi debitado.", "500"));

        FeedbackResponse r = service.analyze("tentei pagar o boleto e deu erro 500");

        assertThat(r.categoria()).isEqualTo(Categoria.PAGAMENTO);
        assertThat(r.sentimento()).isEqualTo(Sentimento.CRITICO);
        assertThat(r.urgencia()).isEqualTo(5);
        assertThat(r.codigoErroIdentificado()).isEqualTo("500");
    }

    @Test
    @DisplayName("limita a urgência à faixa de 1 a 5")
    void limitaUrgencia() {
        llmRetorna().thenReturn(new FeedbackResponse(Categoria.BUG_SISTEMA, Sentimento.NEGATIVO, 9, "Falha.", null));
        assertThat(service.analyze("x").urgencia()).isEqualTo(5);

        llmRetorna().thenReturn(new FeedbackResponse(Categoria.BUG_SISTEMA, Sentimento.NEGATIVO, 0, "Falha.", null));
        assertThat(service.analyze("x").urgencia()).isEqualTo(1);
    }
    @Test
    @DisplayName("aplica valores padrão para campos nulos e trata o código \"null\"")
    void aplicaPadroes() {
        llmRetorna().thenReturn(new FeedbackResponse(null, null, null, "  ", "null"));

        FeedbackResponse r = service.analyze("x");

        assertThat(r.categoria()).isEqualTo(Categoria.OUTRO);
        assertThat(r.sentimento()).isEqualTo(Sentimento.NEUTRO);
        assertThat(r.urgencia()).isEqualTo(1);
        assertThat(r.resumoTecnico()).isEqualTo("Resumo indisponível.");
        assertThat(r.codigoErroIdentificado()).isNull();
    }
    @Test
    @DisplayName("LLM fora do ar vira LlmUnavailableException")
    void llmForaDoAr() {
        llmRetorna().thenThrow(new ResourceAccessException("Connection refused"));

        assertThatThrownBy(() -> service.analyze("x")).isInstanceOf(LlmUnavailableException.class);
    }

}