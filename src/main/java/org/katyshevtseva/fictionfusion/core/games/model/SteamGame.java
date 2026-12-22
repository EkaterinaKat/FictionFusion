package org.katyshevtseva.fictionfusion.core.games.model;

import com.katyshevtseva.hibernate5.HasId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.BatchSize;
import org.katyshevtseva.fictionfusion.core.games.HtmlText;

import javax.persistence.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Set;
import java.util.stream.Collectors;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "steam_game")
public class SteamGame implements HasId {
    private static final String LAST_PLAYED_FORMAT = "dd.MM.yyyy HH:mm";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private Long appId;

    private String title;

    //время в минутах, как его отдаёт Steam
    private Integer playtimeMinutes;

    private Integer playtimeTwoWeeksMinutes;

    @Temporal(TemporalType.TIMESTAMP)
    private Date lastPlayed;

    private String iconUrl;

    //жанры из Steam Store
    //Set, а не List: две коллекции-List Hibernate не может загрузить одним запросом
    //(MultipleBagFetchException), а на Set это не распространяется
    @ElementCollection(fetch = FetchType.EAGER)
    @BatchSize(size = 100)
    @CollectionTable(name = "steam_game_genres", joinColumns = @JoinColumn(name = "game_id"))
    @Column(name = "genre")
    private Set<String> genres;

    //категории из Steam Store
    @ElementCollection(fetch = FetchType.EAGER)
    @BatchSize(size = 100)
    @CollectionTable(name = "steam_game_tags", joinColumns = @JoinColumn(name = "game_id"))
    @Column(name = "tag")
    private Set<String> tags;

    //ссылки на изображения из Steam Store
    private String headerImageUrl;

    private String capsuleImageUrl;

    private String backgroundUrl;

    @Column(columnDefinition = "text")
    private String shortDescription;

    //с HTML-разметкой, как его отдаёт Steam
    @Column(columnDefinition = "text")
    private String detailedDescription;

    //true, когда теги и описания уже запрошены (или Steam их не отдал)
    private Boolean detailsLoaded;

    //игра, в которую играю сейчас; null у старых записей считается false
    //колонка названа is_current: current — зарезервированное слово в PostgreSQL
    @Column(name = "is_current")
    private Boolean current;

    //игра, в которую играли по семейной лицензии: она есть в библиотеке, но не принадлежит мне.
    //null у старых записей считается false
    private Boolean familyShared;

    public boolean isFamilyShared() {
        return Boolean.TRUE.equals(familyShared);
    }

    public String getPlaytimeString() {
        return getTimeString(playtimeMinutes);
    }

    public String getPlaytimeTwoWeeksString() {
        return getTimeString(playtimeTwoWeeksMinutes);
    }

    public String getLastPlayedString() {
        return lastPlayed == null ? "—" : new SimpleDateFormat(LAST_PLAYED_FORMAT).format(lastPlayed);
    }

    public String getGenresString() {
        return joinSorted(genres);
    }

    public String getTagsString() {
        return joinSorted(tags);
    }

    //порядок в Set не гарантирован, поэтому для показа сортируем
    private String joinSorted(Set<String> values) {
        if (values == null || values.isEmpty()) {
            return "—";
        }
        return values.stream().sorted().collect(Collectors.joining(", "));
    }

    public String getShortDescriptionPlain() {
        return HtmlText.toPlainText(shortDescription);
    }

    public String getDetailedDescriptionPlain() {
        return HtmlText.toPlainText(detailedDescription);
    }

    private String getTimeString(Integer minutes) {
        if (minutes == null || minutes == 0) {
            return "—";
        }
        int hours = minutes / 60;
        int restMinutes = minutes % 60;
        if (hours == 0) {
            return restMinutes + " мин";
        }
        return restMinutes == 0 ? hours + " ч" : hours + " ч " + restMinutes + " мин";
    }
}
