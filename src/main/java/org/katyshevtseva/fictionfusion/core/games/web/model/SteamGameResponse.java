package org.katyshevtseva.fictionfusion.core.games.web.model;

import com.google.gson.annotations.SerializedName;
import lombok.Data;

//один элемент массива games из ответа GetOwnedGames
@Data
public class SteamGameResponse {
    private Long appid;
    private String name;

    //все значения времени Steam отдаёт в минутах
    @SerializedName("playtime_forever")
    private Integer playtimeForever;

    //есть только у игр, запускавшихся за последние две недели
    @SerializedName("playtime_2weeks")
    private Integer playtimeTwoWeeks;

    //время последнего запуска в unix-секундах; может отсутствовать или быть 0
    @SerializedName("rtime_last_played")
    private Long lastPlayedUnix;

    @SerializedName("img_icon_url")
    private String iconHash;

    //есть только у игр, в которые играли по семейной лицензии, если запрос был с include_family_licenses.
    //У собственных игр поля нет, поэтому null означает «своя игра» — или что параметр больше не поддерживается
    @SerializedName("family_shared")
    private Boolean familyShared;
}
