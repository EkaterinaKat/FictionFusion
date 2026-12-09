package org.katyshevtseva.fictionfusion.core.films;

import com.katyshevtseva.general.GeneralUtils;
import com.katyshevtseva.hibernate5.HasId;
import com.katyshevtseva.image.ImageContainer;
import org.katyshevtseva.fictionfusion.core.films.model.Film;
import org.katyshevtseva.fictionfusion.core.films.model.PosterState;
import org.katyshevtseva.fictionfusion.core.image.ImageContainerFactory;

import java.io.File;
import java.util.Objects;

public class PosterFileManager {
    public static final String FILM_IMAGE_LOCATION = "E:\\onedrive\\central_image_storage\\films\\";

    public static ImageContainer getPoster(Film film) {
        if (film.getPosterState() == PosterState.LOADED) {
            return ImageContainerFactory.getImageContainer(FILM_IMAGE_LOCATION, formImageFileName(film), 222);
        } else {
            return ImageContainerFactory.getImageContainer(FILM_IMAGE_LOCATION, film.getPosterState().getImageName(), 222);
        }
    }

    public static boolean filmHasPoster(Film film) {
        File[] files = Objects.requireNonNull(new File(FILM_IMAGE_LOCATION).listFiles());
        for (File file : files) {
            if (GeneralUtils.removeExtension(file.getName()).equals(film.getId().toString())) {
                return true;
            }
        }
        return false;
    }

    public static String formImageFileName(HasId hasId) {
        return hasId.getId() + ".jpg";
    }
}
