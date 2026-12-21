package com.portfolio.datasanitizer.util;

import java.util.regex.Pattern;

public final  class PromptInputCleaner {
    private PromptInputCleaner() {
    }

    /** Remove tags de abertura/fechamento com o nome do delimitador, para o usuário não "escapar" da área de dados. */
    public static String stripDelimiter(String text, String tag) {
        Pattern pattern = Pattern.compile("(?i)</?\\s*" + Pattern.quote(tag) + "\\s*>");
        return pattern.matcher(text).replaceAll(" ");
    }
}
