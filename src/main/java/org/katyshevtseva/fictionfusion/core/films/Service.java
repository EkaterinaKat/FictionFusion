package org.katyshevtseva.fictionfusion.core.films;

import com.katyshevtseva.date.DateUtils;
import org.katyshevtseva.fictionfusion.core.Dao;
import org.katyshevtseva.fictionfusion.core.films.model.Film;
import org.katyshevtseva.fictionfusion.core.films.model.FilmGrade;
import org.katyshevtseva.fictionfusion.core.films.model.PosterState;

import java.util.Comparator;
import java.util.Date;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.katyshevtseva.fictionfusion.core.CoreConstants.fictitiousFirstViewDate;

public class Service {

    public static Map<FilmGrade, List<Film>> getFilmsByGrade(String searchString) {
        return Dao.findGradedFilms(searchString).stream()
                .sorted(Comparator.comparing(Film::getTitle))
                .collect(Collectors.groupingBy(Film::getGrade, () -> new EnumMap<>(FilmGrade.class), Collectors.toList()));
    }

    public static String getDateString(Date date) {
        if (date.equals(fictitiousFirstViewDate)) {
            return "**.**.****";
        } else {
            return DateUtils.READABLE_DATE_FORMAT.format(date);
        }
    }

    public static void updatePosterState(Film film, PosterState posterState) {
        film.setPosterState(posterState);
        Dao.saveEdited(film);
    }
}
