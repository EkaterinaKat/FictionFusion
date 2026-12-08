package org.katyshevtseva.fictionfusion.core.games;

import com.katyshevtseva.image.ImageContainer;
import com.katyshevtseva.image.ImageContainerCache;
import org.katyshevtseva.fictionfusion.core.games.model.SteamGame;

import java.io.File;

public class GameImageFileManager {
    public static final String GAMES_IMAGE_LOCATION = "E:\\onedrive\\central_image_storage\\games\\";

    //ширина, с которой Steam отдаёт header_image
    private static final double HEADER_IMAGE_WIDTH = 460;

    private static final ImageContainerCache icc = ImageContainerCache.getInstance();

    public static ImageContainer getHeaderImage(SteamGame game) {
        return icc.getImageContainer(formImageFileName(game), GAMES_IMAGE_LOCATION, HEADER_IMAGE_WIDTH);
    }

    public static boolean gameHasHeaderImage(SteamGame game) {
        return game != null && headerImageExists(game.getAppId());
    }

    public static boolean headerImageExists(Long appId) {
        return appId != null && new File(GAMES_IMAGE_LOCATION + formImageFileName(appId)).exists();
    }

    public static String formImageFileName(SteamGame game) {
        return formImageFileName(game.getAppId());
    }

    public static String formImageFileName(Long appId) {
        return appId + ".jpg";
    }

    //ImageDownloader папку не создаёт, поэтому она создаётся заранее
    public static void ensureDirectoryExists() {
        File directory = new File(GAMES_IMAGE_LOCATION);
        if (!directory.exists() && !directory.mkdirs()) {
            throw new RuntimeException("Не удалось создать папку " + GAMES_IMAGE_LOCATION);
        }
    }
}
