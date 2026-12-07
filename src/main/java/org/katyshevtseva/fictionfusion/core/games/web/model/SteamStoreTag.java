package org.katyshevtseva.fictionfusion.core.games.web.model;

import lombok.Data;

//элемент массива genres или categories из ответа Store API
@Data
public class SteamStoreTag {
    private String id;
    private String description;
}
