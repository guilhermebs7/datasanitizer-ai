package com.portfolio.datasanitizer.controller;

import com.portfolio.datasanitizer.dto.ConfiancaExtracao;
import com.portfolio.datasanitizer.dto.Response.EnderecoResponse;
import com.portfolio.datasanitizer.exception.GlobalExceptionHandler;
import com.portfolio.datasanitizer.exception.LlmResponseParsingException;
import com.portfolio.datasanitizer.exception.LlmUnavailableException;
import com.portfolio.datasanitizer.service.AuditedSanitizationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

//Testa a camada web + @ControllerAdvice(cria um interceptador global de exceções que monitora todos os Controllers da sua aplicação e centraliza o tratamento de erros em um único lugar.)sem subir o contexto Spring completo e sem LLM

@ExtendWith(MockitoExtension.class) //integra o Mockito ao Junit
class SanitizeControllerTest {

    @Mock
    AuditedSanitizationService service;

    MockMvc mockMvc;                        //representa um simulador de requisições HTTP usado para testar seus Controllers sem precisar subir um servidor web real


    @BeforeEach
    void setUp(){
        mockMvc = MockMvcBuilders.standaloneSetup(new SanitizeController(service)) //cria uma instância leve do MockMvc registrando apenas o controller informado (new SanitizeController(service)). O Spring não varre o projeto nem sobe o banco de dados ou segurança, o que faz o teste executar em milisegundos obs: o service é passado como parâmetro porque estamos fazendo a injeção de dependência do construtor de forma manual.
                .setControllerAdvice(new GlobalExceptionHandler())        //como o modo standalone ignora as configurações globais do projeto , essa linha acopla manualmente o seu tratador de exceptions.
                .build();   //finaliza a montagem e entrega o objeto mockMvc pronto para receber as requisições simuladas nos seus teste
    }
    @Test
    @DisplayName("200 com JSON e o header X-Latency-Ms")
    void sucessoComHeaderDeLatencia() throws Exception{
        var dto = new EnderecoResponse("Avenida Caxangá", "402", null, "Cordeiro", "Recife", "PE",
                null, null, ConfiancaExtracao.ALTA);
        when(service.sanitizeAddress(anyString())).thenReturn(new AuditedSanitizationService.Processed<>(dto, 42L));

        mockMvc.perform(post("/api/sanitize/endereco")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rawText\":\"av caxanga 402 cordeiro recife pe\"}"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Latency-Ms", "42"))
                .andExpect(jsonPath("$.cidade").value("Recife"));
    }

    @Test
    @DisplayName("400 (ProblemDetail) para texto vazio")
    void textoVazioRetorna400() throws Exception {
        mockMvc.perform(post("/api/sanitize/endereco")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rawText\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors.rawText").exists());
    }
    @Test
    @DisplayName("400 para lote com mais de 10 textos")
    void loteComMaisDeDezRetorna400() throws Exception {
        String textos = String.join(",", Collections.nCopies(11, "\"rua x 1 recife\""));

        mockMvc.perform(post("/api/sanitize/lote")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tipo\":\"ENDERECO\",\"textos\":[" + textos + "]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.textos").exists());
    }
    @Test
    @DisplayName("503 quando o modelo está indisponível")
    void llmIndisponivelRetorna503() throws Exception {
        when(service.sanitizeAddress(anyString())).thenThrow(new LlmUnavailableException("indisponível", null));

        mockMvc.perform(post("/api/sanitize/endereco")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rawText\":\"rua x 1\"}"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }
    @Test
    @DisplayName("422 quando a resposta do modelo não pode ser interpretada")
    void parseInvalidoRetorna422() throws Exception {
        when(service.analyzeFeedback(anyString())).thenThrow(new LlmResponseParsingException("inválida", null));

        mockMvc.perform(post("/api/sanitize/feedback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rawText\":\"deu erro\"}"))
                .andExpect(status().isUnprocessableEntity());
    }


}