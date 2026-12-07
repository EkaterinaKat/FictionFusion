package org.katyshevtseva.fictionfusion.core.games.web.model;

import lombok.Data;

//весь ответ GetOwnedGames целиком: {"response": {...}}
@Data
public class SteamResponseWrapper {
    private SteamOwnedGamesResponse response;
}
