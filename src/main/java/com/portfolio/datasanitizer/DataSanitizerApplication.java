package com.portfolio.datasanitizer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.web.config.EnableSpringDataWebSupport;

import static org.springframework.data.web.config.EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO;

@SpringBootApplication
@EnableSpringDataWebSupport(pageSerializationMode = VIA_DTO) //essa anotação serve para garantir que os retornos paginas sejam convertidos em JSON limpo, padronizado e seguro
public class DataSanitizerApplication {

    public static void main(String[] args) {
        SpringApplication.run(DataSanitizerApplication.class, args);
    }
}
