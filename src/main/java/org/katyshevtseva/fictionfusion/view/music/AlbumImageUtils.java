package org.katyshevtseva.fictionfusion.view.music;

import com.katyshevtseva.image.ImageContainer;
import org.katyshevtseva.fictionfusion.core.image.ImageContainerFactory;
import org.katyshevtseva.fictionfusion.core.music.entity.Album;

import java.io.File;

public class AlbumImageUtils {
    private static final String ALBUM_IMAGE_LOCATION = "E:\\onedrive\\central_image_storage\\albums\\";
    private static final String ICON_LOCATION = "E:\\onedrive\\central_image_storage\\icons\\";

    public static ImageContainer getImageContainer(Album album) {
        return getImageContainer(album == null ? null : album.getImageName());
    }

    public static ImageContainer getImageContainer(String imageName) {
        if (imageName == null) {
            return ImageContainerFactory.getImageContainer(ICON_LOCATION, "no_image.png", 400);
        }

        if (!new File(ALBUM_IMAGE_LOCATION, imageName).exists()) {
            return ImageContainerFactory.getImageContainer(ICON_LOCATION, "image_not_found.jpg", 400);
        }

        return ImageContainerFactory.getImageContainer(ALBUM_IMAGE_LOCATION, imageName, 400);
    }
}
