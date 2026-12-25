package com.portfolio.datasanitizer.service;

import com.portfolio.datasanitizer.audit.Audit;
import com.portfolio.datasanitizer.audit.AuditStatus;
import com.portfolio.datasanitizer.audit.TipoOperacao;
import com.portfolio.datasanitizer.dto.Response.EnderecoResponse;
import com.portfolio.datasanitizer.dto.Response.FeedbackResponse;
import com.portfolio.datasanitizer.dto.Response.LoteResponse;
import com.portfolio.datasanitizer.repository.AuditRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

@Service
public class AuditedSanitizationService {
    private static final Logger log = LoggerFactory.getLogger(AuditedSanitizationService.class);  // Cria um objeto de log (usando SLF4J) para imprimir mensagens informativas e de aviso no console da aplicação.

    public record Processed<T>(T data, long latencyMs){
        //Define um record (estrutura imutável do Java) genérico (<T>) usado para empacotar juntos dois valores de retorno: o dado processado (data) e o tempo que levou em milissegundos (latencyMs).
    }
    private final EnderecoSanitizerService enderecoService;
    private final FeedbackAnalyzerService feedbackService;
    private final AuditRepository auditRepository;
    private final JsonMapper jsonMapper;
    private final String modelName;


    public AuditedSanitizationService(EnderecoSanitizerService enderecoService,
                                      FeedbackAnalyzerService feedbackService,
                                      AuditRepository auditRepository,
                                      JsonMapper jsonMapper,
                                      @Value("${spring.ai.ollama.chat.model}")  String modelName) { //spring.ai.ollama lê o nome do modelo configurado no arquivo aplication.prpriets
        this.enderecoService = enderecoService;
        this.feedbackService = feedbackService;
        this.auditRepository = auditRepository;
        this.jsonMapper = jsonMapper;
        this.modelName = modelName;
    }
    public Processed<EnderecoResponse> sanitizeAddress(String rawText) {   //• Recebe um texto bruto (rawText) para higienização de endereço e delega a execução para o método privado execute, passando o tipo ENDERECO e a referência do método enderecoService::sanitize.
        return execute(TipoOperacao.ENDERECO, rawText, enderecoService::sanitize);
    }
    public Processed<FeedbackResponse> analyzeFeedback(String rawText) {
        return execute(TipoOperacao.FEEDBACK, rawText, feedbackService::analyze);
    }
    /** Processa em sequência; uma falha em um item não derruba o lote inteiro. */
    public LoteResponse processBatch(TipoOperacao tipo, List<String> textos) {
        Function<String, Object> operacao = switch (tipo) {
            case ENDERECO -> raw -> enderecoService.sanitize(raw);
            case FEEDBACK -> raw -> feedbackService.analyze(raw);
        };

        List<LoteResponse.Item> itens = new ArrayList<>();
        int sucessos = 0;
        for (int i = 0; i < textos.size(); i++) {
            try {
                Processed<Object> p = execute(tipo, textos.get(i), operacao);
                itens.add(new LoteResponse.Item(i, AuditStatus.SUCESSO, p.data(), null));
                sucessos++;
            } catch (RuntimeException e) {
                itens.add(new LoteResponse.Item(i, AuditStatus.FRACASSADA, null, e.getMessage()));
            }
        }
        return new LoteResponse(tipo, textos.size(), sucessos, itens);
    }
    private <T> Processed<T> execute(TipoOperacao tipo, String rawText, Function<String, T> operacao) {
        long inicio = System.nanoTime();    //cronômetro  começa
        try {
            T resultado = operacao.apply(rawText); //chama o serviço que fala com o Ollama
            long ms = elapsedMs(inicio); //cronômetro para
            salvar(tipo, rawText, jsonMapper.writeValueAsString(resultado), ms, AuditStatus.SUCESSO, null); //grava a latência(latência= tempo de atraso de um ação)  na auditoria
            log.info("{} processado com sucesso em {} ms (modelo {})", tipo, ms, modelName);
            return new Processed<>(resultado, ms);      //devolve o dado + tempo
        } catch (RuntimeException e) {
            long ms = elapsedMs(inicio);
            salvar(tipo, rawText, null, ms, AuditStatus.FRACASSADA, truncar(e.getMessage()));
            log.warn("{} falhou após {} ms: {}", tipo, ms, e.getMessage());
            throw e;
        }
    }

    private void salvar(TipoOperacao tipo, String texto, String json, long ms, AuditStatus status, String erro) {
        auditRepository.save(new Audit(tipo, texto, json, ms, modelName, status, erro));
    }

    private long elapsedMs(long inicioNanos) {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - inicioNanos);
    }

    private String truncar(String mensagem) {
        if (mensagem == null) {
            return null;
        }
        return mensagem.length() <= 500 ? mensagem : mensagem.substring(0, 500);
    }


}
