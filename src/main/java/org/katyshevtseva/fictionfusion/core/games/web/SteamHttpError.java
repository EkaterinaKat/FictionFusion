package org.katyshevtseva.fictionfusion.core.games.web;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

class SteamHttpError {
    private static final Pattern CODE_PATTERN = Pattern.compile("code: (\\d{3})");

    /**
     * HttpHelper в сообщении об ошибке отдаёт полный URL, а в нём может быть ключ,
     * поэтому наружу отдаём только код ответа.
     */
    static String describe(Exception e) {
        String message = e.getMessage();
        if (message != null) {
            Matcher matcher = CODE_PATTERN.matcher(message);
            if (matcher.find()) {
                return "HTTP " + matcher.group(1);
            }
        }
        return "код ответа неизвестен";
    }
}
