package org.katyshevtseva.fictionfusion.core.games;

import org.katyshevtseva.fictionfusion.core.Dao;
import org.katyshevtseva.fictionfusion.core.games.model.SteamGame;
import org.katyshevtseva.fictionfusion.core.games.model.SteamSync;
import org.katyshevtseva.fictionfusion.core.games.web.GameHeaderLoader;
import org.katyshevtseva.fictionfusion.core.games.web.SteamApi;
import org.katyshevtseva.fictionfusion.core.games.web.SteamStoreApi;
import org.katyshevtseva.fictionfusion.core.games.web.model.SteamAppDetailsData;
import org.katyshevtseva.fictionfusion.core.games.web.model.SteamAppDetailsEntry;
import org.katyshevtseva.fictionfusion.core.games.web.model.SteamGameResponse;
import org.katyshevtseva.fictionfusion.core.games.web.model.SteamOwnedGamesResponse;
import org.katyshevtseva.fictionfusion.core.games.web.model.SteamStoreTag;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.text.SimpleDateFormat;

public class SteamGameService {
    private static final String ICON_URL_TEMPLATE =
            "https://media.steampowered.com/steamcommunity/public/images/apps/%d/%s.jpg";

    //Steam Store отдаёт около 200 запросов за 5 минут с одного IP, поэтому пауза между запросами
    private static final long DETAILS_REQUEST_PAUSE_MILLIS = 1000;

    private static final String LAST_SYNC_FORMAT = "dd.MM.yyyy HH:mm";

    //true — перезагрузить жанры, категории, описания и ссылки на изображения для всех игр,
    //игнорируя detailsLoaded. Нужно было один раз, чтобы старые записи получили новые поля.
    private static final boolean IGNORE_DETAILS_LOADED_FLAG = false;

    /**
     * Запрос к Steam без обращения к БД — можно вызывать из фонового потока.
     */
    public static List<SteamGameResponse> loadFromSteam() throws Exception {
        SteamConfig.validate();
        SteamOwnedGamesResponse response = SteamApi.getOwnedGames(SteamConfig.getApiKey(), SteamConfig.getSteamId());
        return response.getGames() == null ? Collections.emptyList() : response.getGames();
    }

    /**
     * Сохраняет полученные из Steam игры: новые добавляются, существующие обновляются по appId.
     */
    public static SyncResult saveGames(List<SteamGameResponse> steamGames) {
        int created = 0;
        int updated = 0;

        for (SteamGameResponse steamGame : steamGames) {
            if (steamGame.getAppid() == null) {
                continue;
            }

            SteamGame game = Dao.findGameByAppId(steamGame.getAppid());
            boolean isNew = game == null;
            if (isNew) {
                game = new SteamGame();
                game.setAppId(steamGame.getAppid());
                game.setDetailsLoaded(false);
            }

            fill(game, steamGame);

            if (isNew) {
                Dao.saveNew(game);
                created++;
            } else {
                Dao.saveEdited(game);
                updated++;
            }
        }

        return new SyncResult(steamGames.size(), created, updated);
    }

    public static List<SteamGame> getAllGamesSortedByPlaytime() {
        List<SteamGame> games = Dao.getAllGames();
        games.sort((first, second) -> {
            int firstPlaytime = first.getPlaytimeMinutes() == null ? 0 : first.getPlaytimeMinutes();
            int secondPlaytime = second.getPlaytimeMinutes() == null ? 0 : second.getPlaytimeMinutes();
            return Integer.compare(secondPlaytime, firstPlaytime);
        });
        return games;
    }

    /**
     * Игры, для которых теги и описания ещё не запрашивались.
     */
    public static List<Long> getAppIdsWithoutDetails() {
        List<Long> appIds = new ArrayList<>();
        for (SteamGame game : Dao.getAllGames()) {
            if (game.getAppId() != null
                    && (IGNORE_DETAILS_LOADED_FLAG || !Boolean.TRUE.equals(game.getDetailsLoaded()))) {
                appIds.add(game.getAppId());
            }
        }
        return appIds;
    }

    /**
     * Запросы к Steam Store без обращения к БД — можно вызывать из фонового потока.
     * При ошибке загрузка останавливается: недогруженные игры останутся с detailsLoaded = false
     * и будут догружены при следующей синхронизации.
     */
    public static DetailsLoadResult fetchDetails(List<Long> appIds, Consumer<String> progressListener)
            throws InterruptedException {
        Map<Long, SteamAppDetailsData> details = new LinkedHashMap<>();
        String stopReason = null;

        for (int i = 0; i < appIds.size(); i++) {
            if (i > 0) {
                Thread.sleep(DETAILS_REQUEST_PAUSE_MILLIS);
            }

            Long appId = appIds.get(i);
            try {
                SteamAppDetailsEntry entry = SteamStoreApi.getAppDetails(appId);
                //data == null, если Steam ответил success: false
                SteamAppDetailsData data = entry.isSuccess() ? entry.getData() : null;
                details.put(appId, data);

                //header скачивается сразу, чтобы при показе игры не обращаться к сети
                if (data != null) {
                    GameHeaderLoader.loadHeaderImage(appId, data.getHeaderImage());
                }
            } catch (Exception e) {
                stopReason = "остановлено на appId " + appId + ": " + e.getMessage();
                break;
            }

            progressListener.accept("Загрузка тегов и описаний: " + (i + 1) + " из " + appIds.size());
        }

        return new DetailsLoadResult(appIds.size(), details, stopReason);
    }

    /**
     * Когда последний раз были обновлены данные всех игр сразу.
     */
    public static String getLastSyncString() {
        SteamSync sync = Dao.getSteamSync();
        if (sync == null || sync.getLastSyncDate() == null) {
            return "ещё не обновлялось";
        }
        return new SimpleDateFormat(LAST_SYNC_FORMAT).format(sync.getLastSyncDate());
    }

    /**
     * Вызывается, когда синхронизация прошла полностью: список игр и все подробности.
     */
    public static void markSyncCompleted() {
        SteamSync sync = Dao.getSteamSync();
        if (sync == null) {
            sync = new SteamSync();
            sync.setLastSyncDate(new Date());
            Dao.saveNew(sync);
        } else {
            sync.setLastSyncDate(new Date());
            Dao.saveEdited(sync);
        }
    }

    /**
     * Записывает теги и описания в БД.
     */
    public static int applyDetails(DetailsLoadResult result) {
        int updated = 0;

        for (Map.Entry<Long, SteamAppDetailsData> entry : result.details().entrySet()) {
            SteamGame game = Dao.findGameByAppId(entry.getKey());
            if (game == null) {
                continue;
            }

            SteamAppDetailsData data = entry.getValue();
            if (data != null) {
                game.setGenres(extractDescriptions(data.getGenres()));
                game.setTags(extractDescriptions(data.getCategories()));
                game.setShortDescription(data.getShortDescription());
                game.setDetailedDescription(data.getDetailedDescription());
                game.setHeaderImageUrl(data.getHeaderImage());
                game.setCapsuleImageUrl(data.getCapsuleImage());
                game.setBackgroundUrl(data.getBackground());
            }
            //если Steam не отдал данные, повторно их не запрашиваем
            game.setDetailsLoaded(true);

            Dao.saveEdited(game);
            updated++;
        }

        return updated;
    }

    private static Set<String> extractDescriptions(List<SteamStoreTag> steamTags) {
        Set<String> descriptions = new LinkedHashSet<>();
        if (steamTags == null) {
            return descriptions;
        }
        for (SteamStoreTag steamTag : steamTags) {
            String description = steamTag.getDescription();
            if (description != null && !description.isBlank()) {
                descriptions.add(description);
            }
        }
        return descriptions;
    }

    private static void fill(SteamGame game, SteamGameResponse steamGame) {
        game.setTitle(steamGame.getName());
        game.setPlaytimeMinutes(orZero(steamGame.getPlaytimeForever()));
        game.setPlaytimeTwoWeeksMinutes(orZero(steamGame.getPlaytimeTwoWeeks()));
        game.setLastPlayed(toDate(steamGame.getLastPlayedUnix()));
        game.setIconUrl(toIconUrl(steamGame));
    }

    private static Integer orZero(Integer value) {
        return value == null ? 0 : value;
    }

    private static Date toDate(Long unixSeconds) {
        //0 Steam отдаёт для игр, которые ни разу не запускались
        if (unixSeconds == null || unixSeconds == 0) {
            return null;
        }
        return new Date(unixSeconds * 1000L);
    }

    private static String toIconUrl(SteamGameResponse steamGame) {
        if (steamGame.getIconHash() == null || steamGame.getIconHash().isBlank()) {
            return null;
        }
        return String.format(ICON_URL_TEMPLATE, steamGame.getAppid(), steamGame.getIconHash());
    }

    public record SyncResult(int total, int created, int updated) {
    }

    public record DetailsLoadResult(int requested, Map<Long, SteamAppDetailsData> details, String stopReason) {
    }
}
