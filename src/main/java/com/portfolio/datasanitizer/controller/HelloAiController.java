package com.portfolio.datasanitizer.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/hello")
public class HelloAiController {

    private final ChatClient chatClient;

    public HelloAiController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    public record HelloResponse(String resposta) {}

    @GetMapping
    public HelloResponse hello(
            @RequestParam(defaultValue = "Diga olá em uma frase.") String mensagem) {
        String resposta = chatClient.prompt()
                .system("Você é um assistente conciso. Responda sempre em português do Brasil.")
                .user(mensagem)
                .call()
                .content();
        return new HelloResponse(resposta);
    }
}
