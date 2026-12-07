package org.katyshevtseva.fictionfusion.core.games.web.model;

import com.google.gson.annotations.SerializedName;
import lombok.Data;

import java.util.List;

//поле data из ответа Store API (appdetails)
@Data
public class SteamAppDetailsData {
    private String name;

    @SerializedName("short_description")
    private String shortDescription;

    //с HTML-разметкой
    @SerializedName("detailed_description")
    private String detailedDescription;

    private List<SteamStoreTag> genres;

    private List<SteamStoreTag> categories;

    //ссылки на изображения в магазине
    @SerializedName("header_image")
    private String headerImage;

    @SerializedName("capsule_image")
    private String capsuleImage;

    private String background;
}
