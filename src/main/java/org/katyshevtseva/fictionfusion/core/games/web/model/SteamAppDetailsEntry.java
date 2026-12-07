package org.katyshevtseva.fictionfusion.core.games.web.model;

import lombok.Data;

//значение по ключу appid в ответе Store API
@Data
public class SteamAppDetailsEntry {
    //false для удалённых из магазина, недоступных в регионе и несуществующих приложений
    private boolean success;
    private SteamAppDetailsData data;
}
