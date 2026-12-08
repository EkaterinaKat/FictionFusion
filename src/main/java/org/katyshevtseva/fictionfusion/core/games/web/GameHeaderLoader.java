package org.katyshevtseva.fictionfusion.core.games.web;

import com.katyshevtseva.web.ImageDownloader;
import org.katyshevtseva.fictionfusion.core.NbLogger;
import org.katyshevtseva.fictionfusion.core.games.GameImageFileManager;

/**
 * Загружает header игры в локальное хранилище, чтобы при показе не обращаться к сети.
 */
public class GameHeaderLoader {

    /**
     * Ошибка загрузки не прерывает синхронизацию: картинка останется нескачанной
     * и будет загружена при следующей синхронизации.
     */
    public static void loadHeaderImage(Long appId, String headerImageUrl) {
        if (appId == null || headerImageUrl == null || headerImageUrl.isBlank()) {
            return;
        }
        if (GameImageFileManager.headerImageExists(appId)) {
            return;
        }

        try {
            GameImageFileManager.ensureDirectoryExists();
            ImageDownloader.download(GameImageFileManager.GAMES_IMAGE_LOCATION,
                    GameImageFileManager.formImageFileName(appId), headerImageUrl);
        } catch (Exception e) {
            NbLogger.log("Не удалось загрузить header игры " + appId + ": " + e.getMessage());
        }
    }
}
