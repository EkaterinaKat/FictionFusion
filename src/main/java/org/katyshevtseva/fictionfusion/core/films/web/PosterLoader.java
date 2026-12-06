package org.katyshevtseva.fictionfusion.core.films.web;

import org.katyshevtseva.fictionfusion.core.films.model.Film;
import org.katyshevtseva.fictionfusion.core.films.model.PosterState;
import com.katyshevtseva.web.ImageDownloader;

import static org.katyshevtseva.fictionfusion.core.films.PosterFileManager.FILM_IMAGE_LOCATION;
import static org.katyshevtseva.fictionfusion.core.films.PosterFileManager.formImageFileName;
import static org.katyshevtseva.fictionfusion.core.films.Service.updatePosterState;
import static org.katyshevtseva.fictionfusion.core.films.model.PosterState.*;

public class PosterLoader {

    public static void loadPosterBySavedUrl(Film film) {
        if (film.getPosterState() == PosterState.LOADED) {
            return;
        }
        if (film.getPosterUrl() == null) {
            updatePosterState(film, URL_NOT_FOUND);
            return;
        }

        try {
            ImageDownloader.download(FILM_IMAGE_LOCATION, formImageFileName(film), ImageUrlFixer.fix(film.getPosterUrl()));
            updatePosterState(film, LOADED);
        } catch (Exception e) {
            updatePosterState(film, ERROR);
        }
    }
}
