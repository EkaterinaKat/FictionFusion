package org.katyshevtseva.fictionfusion.core.games.web.model;

import com.google.gson.annotations.SerializedName;
import lombok.Data;

import java.util.List;

//поле response из ответа GetOwnedGames
@Data
public class SteamOwnedGamesResponse {
    @SerializedName("game_count")
    private Integer gameCount;

    private List<SteamGameResponse> games;
}
