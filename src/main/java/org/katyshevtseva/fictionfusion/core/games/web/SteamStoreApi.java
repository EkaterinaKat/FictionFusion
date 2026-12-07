package org.katyshevtseva.fictionfusion.core.games.web;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.katyshevtseva.web.HttpHelper;
import com.katyshevtseva.web.Response;
import org.katyshevtseva.fictionfusion.core.games.web.model.SteamAppDetailsEntry;

import java.util.List;
import java.util.Map;

/**
 * Store API: жанры, категории, описания и ссылки на изображения игры. Ключ не нужен.
 * Несколько appid в одном запросе не поддерживаются — только один.
 */
public class SteamStoreApi {
    private static final String APP_DETAILS_URL = "https://store.steampowered.com/api/appdetails?appids=%d&l=russian";
    private static final String COUNTRY_PARAMETER = "&cc=%s";

    //страны, в которых игра может продаваться, если она недоступна в регионе запроса
    private static final List<String> FALLBACK_COUNTRIES = List.of("us", "gb");

    private static final Gson GSON = new Gson();

    /**
     * Данные игры для региона, который Steam определяет по IP.
     */
    public static SteamAppDetailsEntry getAppDetails(long appId) throws Exception {
        return getAppDetails(appId, null);
    }

    /**
     * Если в регионе firstCountry (null — регион по IP) игра недоступна,
     * запрос повторяется для стран из FALLBACK_COUNTRIES.
     */
    static SteamAppDetailsEntry getAppDetails(long appId, String firstCountry) throws Exception {
        SteamAppDetailsEntry entry = request(appId, firstCountry);
        if (entry.isSuccess()) {
            return entry;
        }

        for (String country : FALLBACK_COUNTRIES) {
            entry = request(appId, country);
            if (entry.isSuccess()) {
                return entry;
            }
        }

        return entry;
    }

    static SteamAppDetailsEntry request(long appId, String country) throws Exception {
        String url = String.format(APP_DETAILS_URL, appId)
                + (country == null ? "" : String.format(COUNTRY_PARAMETER, country));

        Response response;
        try {
            response = HttpHelper.get(url);
        } catch (Exception e) {
            throw new RuntimeException("Не удалось обратиться к Steam Store (" + SteamHttpError.describe(e) + ")");
        }

        if (!response.codeIsPositive()) {
            throw new RuntimeException("Steam Store вернул код " + response.getCode());
        }

        //ответ — объект с ключом-appid, поэтому парсим в Map, а не в класс
        Map<String, SteamAppDetailsEntry> entries = GSON.fromJson(response.getBody(),
                new TypeToken<Map<String, SteamAppDetailsEntry>>() {
                }.getType());

        if (entries == null) {
            throw new RuntimeException("Steam Store вернул пустой ответ для appId " + appId);
        }

        SteamAppDetailsEntry entry = entries.get(String.valueOf(appId));
        return entry == null ? new SteamAppDetailsEntry() : entry;
    }
}
