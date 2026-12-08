package org.katyshevtseva.fictionfusion.other;

import com.katyshevtseva.web.ImageDownloader;
import org.katyshevtseva.fictionfusion.core.Dao;
import org.katyshevtseva.fictionfusion.core.games.GameImageFileManager;
import org.katyshevtseva.fictionfusion.core.games.model.SteamGame;
import org.katyshevtseva.fictionfusion.core.games.web.SteamStoreApi;
import org.katyshevtseva.fictionfusion.core.games.web.model.SteamAppDetailsEntry;

import java.util.ArrayList;
import java.util.List;

import static org.katyshevtseva.fictionfusion.core.games.GameImageFileManager.GAMES_IMAGE_LOCATION;
import static org.katyshevtseva.fictionfusion.core.games.GameImageFileManager.formImageFileName;

/**
 * ВРЕМЕННЫЙ класс. Проходит по всем играм в базе и загружает header для тех,
 * у кого нет файла в папке GAMES_IMAGE_LOCATION. Если ссылки в базе нет, она запрашивается
 * из Steam Store. Запускать через main, потом удалить.
 */
public class TempGameHeaderReloader {

    //Steam Store отдаёт около 200 запросов за 5 минут с одного IP, поэтому пауза между запросами
    private static final long STORE_REQUEST_PAUSE_MILLIS = 1000;

    public static void main(String[] args) throws Exception {
        List<SteamGame> games = Dao.getAllGames();
        int alreadyHave = 0, loaded = 0;
        List<String> noUrl = new ArrayList<>();
        List<String> failed = new ArrayList<>();

        GameImageFileManager.ensureDirectoryExists();

        System.out.println("Всего игр: " + games.size());

        for (SteamGame game : games) {
            if (GameImageFileManager.gameHasHeaderImage(game)) {
                alreadyHave++;
                continue;
            }

            String description = game.getAppId() + " " + game.getTitle();

            String url = game.getHeaderImageUrl();
            if (url == null || url.isBlank()) {
                url = requestHeaderUrl(game.getAppId());
            }

            if (url == null || url.isBlank()) {
                noUrl.add(description);
                System.out.println("НЕТ ССЫЛКИ  " + description);
                continue;
            }

            try {
                ImageDownloader.download(GAMES_IMAGE_LOCATION, formImageFileName(game), url);
                loaded++;
                System.out.println("OK      " + description);
            } catch (Exception e) {
                failed.add(description + " | " + url + " | " + e.getMessage());
                System.out.println("ОШИБКА  " + description + " | " + e.getMessage());
            }
        }

        System.out.println();
        System.out.println("===== Итог =====");
        System.out.println("Header уже был:  " + alreadyHave);
        System.out.println("Загружено:       " + loaded);
        System.out.println("Нет ссылки:      " + noUrl.size());
        System.out.println("Ошибка загрузки: " + failed.size());

        if (!noUrl.isEmpty()) {
            System.out.println("\n--- Нет ссылки на header ---");
            noUrl.forEach(System.out::println);
        }
        if (!failed.isEmpty()) {
            System.out.println("\n--- Не удалось загрузить ---");
            failed.forEach(System.out::println);
        }

        System.exit(0);
    }

    private static String requestHeaderUrl(Long appId) throws Exception {
        if (appId == null) {
            return null;
        }

        Thread.sleep(STORE_REQUEST_PAUSE_MILLIS);
        SteamAppDetailsEntry entry = SteamStoreApi.getAppDetails(appId);
        if (!entry.isSuccess() || entry.getData() == null) {
            return null;
        }
        return entry.getData().getHeaderImage();
    }
}
