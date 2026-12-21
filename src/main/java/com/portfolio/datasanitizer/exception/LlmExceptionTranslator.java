package com.portfolio.datasanitizer.exception;

import org.springframework.web.client.RestClientException;

import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.net.http.HttpTimeoutException;

/** Converte falhas genéricas da chamada ao LLM em exceções de domínio (503 ou 422). */
public final class LlmExceptionTranslator {

    private LlmExceptionTranslator() {
    }

    public static RuntimeException translate(RuntimeException e) {
        if (e instanceof LlmUnavailableException || e instanceof LlmResponseParsingException) {
            return e;
        }
        for (Throwable t = e; t != null; t = t.getCause()) {
            if (t instanceof RestClientException || t instanceof ConnectException
                    || t instanceof SocketTimeoutException || t instanceof UnknownHostException
                    || t instanceof HttpTimeoutException) {
                return new LlmUnavailableException("O modelo de IA está indisponível no momento.", e);
            }
        }
        return new LlmResponseParsingException(
                "Não foi possível interpretar a resposta do modelo no formato esperado.", e);
    }
}
