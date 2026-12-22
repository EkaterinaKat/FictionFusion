package org.katyshevtseva.fictionfusion.core.games.web;

import com.katyshevtseva.web.HttpHelper;
import com.katyshevtseva.web.Response;
import org.katyshevtseva.fictionfusion.core.games.web.model.SteamOwnedGamesResponse;
import org.katyshevtseva.fictionfusion.core.games.web.model.SteamResponseWrapper;

public class SteamApi {
    private static final String OWNED_GAMES_URL = "https://api.steampowered.com/IPlayerService/GetOwnedGames/v1/";

    /**
     * Все игры профиля со временем в игре и временем последнего запуска, включая игры,
     * в которые играли по семейной лицензии, но не владеют ими.
     * Ключ и steamid не логируются: при ошибке в сообщение попадает только код ответа.
     */
    public static SteamOwnedGamesResponse getOwnedGames(String apiKey, String steamId) throws Exception {
        String query = OWNED_GAMES_URL
                + "?key=" + apiKey
                + "&steamid=" + steamId
                + "&include_appinfo=1"
                + "&include_played_free_games=1"
                //недокументированный параметр: без него семейные игры в ответе отсутствуют.
                //Steam помечает такие игры полем family_shared; если параметр перестанет поддерживаться, поля не будет
                + "&include_family_licenses=1"
                + "&format=json";

        Response response;
        try {
            response = HttpHelper.get(query);
        } catch (Exception e) {
            //сообщение HttpHelper содержит полный URL вместе с ключом, поэтому дальше его не пробрасываем
            throw new RuntimeException("Не удалось обратиться к Steam (" + SteamHttpError.describe(e)
                    + "). Проверь ключ, SteamID и доступ к сети");
        }

        if (!response.codeIsPositive()) {
            throw new RuntimeException("Steam вернул код " + response.getCode());
        }

        SteamResponseWrapper wrapper = response.parceBody(SteamResponseWrapper.class);
        if (wrapper == null || wrapper.getResponse() == null) {
            //Steam отдаёт пустой response, если профиль закрыт или ключ не подходит к этому steamid
            throw new RuntimeException("Steam вернул пустой ответ: проверь ключ, SteamID и приватность профиля");
        }
        return wrapper.getResponse();
    }

}
