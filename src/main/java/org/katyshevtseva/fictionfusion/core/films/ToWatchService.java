package org.katyshevtseva.fictionfusion.core.films;

import org.katyshevtseva.fictionfusion.core.Dao;
import org.katyshevtseva.fictionfusion.core.films.model.Film;
import org.katyshevtseva.fictionfusion.core.films.model.FilmGenre;
import org.katyshevtseva.fictionfusion.core.films.model.FilmGrade;
import org.katyshevtseva.fictionfusion.core.films.model.FilmStatus;
import org.katyshevtseva.fictionfusion.core.films.model.PosterState;
import org.katyshevtseva.fictionfusion.core.films.model.Type;
import org.katyshevtseva.fictionfusion.core.films.web.PosterLoader;
import org.katyshevtseva.fictionfusion.core.films.web.model.FilmResponse;
import org.katyshevtseva.fictionfusion.core.films.web.model.GenreResponse;

import java.util.*;
import java.util.stream.Collectors;

import static org.katyshevtseva.fictionfusion.core.films.model.FilmStatus.TO_WATCH;
import static org.katyshevtseva.fictionfusion.core.films.model.FilmStatus.WATCHED;

public class ToWatchService {

    public static List<Film> getFilmsToWatch() {
        //фильтрация по статусу и жанры — в запросе, раньше выгружались все фильмы и фильтровались в приложении
        return Dao.findFilmsToWatch().stream()
                .sorted(Comparator.comparing(Film::getToWatchAddingDate).reversed())
                .collect(Collectors.toList());
    }

    public static void saveToWatchFilm(FilmResponse response) throws Exception {
        Film existing = Dao.findFilmByKpId(response.getId());
        if (existing != null) {
            StatusService.wantToWatchFilm(existing);
        } else {
            saveNewFilm(response, TO_WATCH, null, null, new Date());
        }
    }

    public static void saveWatchedFilm(FilmResponse response, FilmGrade grade, Date date) throws Exception {
        Film existing = Dao.findFilmByKpId(response.getId());
        if (existing != null) {
            StatusService.watched(existing, grade, date);
        } else {
            List<Date> dates = new ArrayList<>();
            dates.add(date);
            saveNewFilm(response, WATCHED, grade, dates, null);
        }
    }

    private static void saveNewFilm(FilmResponse response, FilmStatus status, FilmGrade grade,
                                    List<Date> dates, Date toWatchAddingDate) throws Exception {
        Set<FilmGenre> genres = convertResponseGenresToEntity(response.getGenres());
        Film film = new Film(
                null,
                response.getId(),
                response.getPoster().getUrl(),
                response.getName(),
                response.getYear(),
                grade,
                status,
                dates,
                PosterState.NOT_LOADED,
                response.getDescription(),
                genres,
                response.getMovieLength(),
                toWatchAddingDate,
                Type.getByResponseString(response.getType()),
                false,
                0,
                0,
                null
        );
        Film savedFilm = Dao.saveNewFilm(film);
        PosterLoader.loadPosterBySavedUrl(savedFilm);
        AdditionalInfoService.loadAdditionalInfo(film);
    }

    public static Set<FilmGenre> convertResponseGenresToEntity(List<GenreResponse> genreResponses) {
        Set<FilmGenre> result = new HashSet<>();
        for (GenreResponse response : genreResponses) {
            FilmGenre genre = Dao.findFilmGenreByTitle(response.getName());
            if (genre == null) {
                genre = Dao.saveNewGenre(new FilmGenre(response.getName()));
            }
            result.add(genre);
        }
        if (result.size() != genreResponses.size()) {
            throw new RuntimeException("Что-то пошло не так с жанрами");
        }
        return result;
    }
}
