package org.katyshevtseva.fictionfusion.core.films.web;

/**
 * Домен image.openmoviedb.com перестал существовать.
 * Старые ссылки, сохранённые в БД, переписываются на актуальные адреса Кинопоиска.
 */
public class ImageUrlFixer {
    private static final String OLD_HOST = "https://image.openmoviedb.com/";

    public static String fix(String url) {
        if (url == null || !url.startsWith(OLD_HOST)) {
            return url;
        }
        String path = url.substring(OLD_HOST.length());
        if (path.startsWith("kinopoisk-images/")) {
            return "https://avatars.mds.yandex.net/get-kinopoisk-image/" + path.substring("kinopoisk-images/".length());
        }
        if (path.startsWith("kinopoisk-ott-images/")) {
            return "https://avatars.mds.yandex.net/get-ott/" + path.substring("kinopoisk-ott-images/".length());
        }
        if (path.startsWith("kinopoisk-st-images/")) {
            return "https://st.kp.yandex.net/images/" + path.substring("kinopoisk-st-images/".length());
        }
        return url;
    }
}
