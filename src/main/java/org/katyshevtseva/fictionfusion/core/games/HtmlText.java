package org.katyshevtseva.fictionfusion.core.games;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Описания Steam приходят с HTML-разметкой. В БД они хранятся как есть,
 * а для показа в интерфейсе переводятся в обычный текст.
 */
public final class HtmlText {
    private static final Pattern LINE_BREAK_TAG = Pattern.compile("(?i)<\\s*(br|/p|/div|/li|/h[1-6]|/tr)[^>]*>");
    private static final Pattern LIST_ITEM_TAG = Pattern.compile("(?i)<\\s*li[^>]*>");
    private static final Pattern ANY_TAG = Pattern.compile("<[^>]+>");
    private static final Pattern NUMERIC_ENTITY = Pattern.compile("&#(\\d+);");
    private static final Pattern SPACES = Pattern.compile("[ \\t]+");
    private static final Pattern SPACES_AROUND_LINE_BREAK = Pattern.compile(" *\\n *");
    private static final Pattern REPEATED_LINE_BREAKS = Pattern.compile("\\n{3,}");

    private HtmlText() {
    }

    public static String toPlainText(String html) {
        if (html == null || html.isBlank()) {
            return "";
        }

        String text = LINE_BREAK_TAG.matcher(html).replaceAll("\n");
        text = LIST_ITEM_TAG.matcher(text).replaceAll("• ");
        text = ANY_TAG.matcher(text).replaceAll("");
        text = decodeEntities(text);

        text = SPACES.matcher(text).replaceAll(" ");
        text = SPACES_AROUND_LINE_BREAK.matcher(text).replaceAll("\n");
        text = REPEATED_LINE_BREAKS.matcher(text).replaceAll("\n\n");

        return text.trim();
    }

    private static String decodeEntities(String text) {
        String result = text
                .replace("&nbsp;", " ")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&quot;", "\"")
                .replace("&#39;", "'")
                .replace("&apos;", "'");
        //&amp; разбираем последним, иначе &amp;lt; превратится в <
        result = result.replace("&amp;", "&");

        Matcher matcher = NUMERIC_ENTITY.matcher(result);
        StringBuilder stringBuilder = new StringBuilder();
        while (matcher.find()) {
            matcher.appendReplacement(stringBuilder,
                    Matcher.quoteReplacement(String.valueOf((char) Integer.parseInt(matcher.group(1)))));
        }
        matcher.appendTail(stringBuilder);
        return stringBuilder.toString();
    }
}
