package org.katyshevtseva.fictionfusion.core.series;

import org.katyshevtseva.fictionfusion.core.Dao;
import org.katyshevtseva.fictionfusion.core.series.model.Series;
import org.katyshevtseva.fictionfusion.core.series.model.SeriesGrade;
import org.katyshevtseva.fictionfusion.core.series.model.SeriesState;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SeriesService {

    public static void save(Series existing, String title, SeriesState state, SeriesGrade grade,
                            String comment, Date start, Date end, boolean isAnime) {
        title = title.trim();
        comment = comment.trim();

        if (existing == null) {
            existing = new Series();
            existing.setValues(title, state, grade, comment, start, end, isAnime);
            Dao.saveNew(existing);
        }
        existing.setValues(title, state, grade, comment, start, end, isAnime);
        Dao.saveEdited(existing);
    }

    /**
     * Сериалы, разложенные по состояниям: один запрос на все состояния вместо запроса на каждое.
     */
    public static Map<SeriesState, List<Series>> getSeriesByState(String searchString, AnimeCategory animeCategory) {
        Map<SeriesState, List<Series>> seriesByState = new HashMap<>();

        for (Series series : Dao.findSeries(searchString)) {
            if (!matchesAnimeCategory(series, animeCategory)) {
                continue;
            }
            seriesByState.computeIfAbsent(series.getState(), state -> new ArrayList<>()).add(series);
        }

        for (List<Series> series : seriesByState.values()) {
            series.sort(Comparator.comparing(Series::getTitle));
        }
        return seriesByState;
    }

    private static boolean matchesAnimeCategory(Series series, AnimeCategory animeCategory) {
        switch (animeCategory) {
            case ALL:
                return true;
            case NOT_ANIME:
                return !series.getIsAnime();
            case ANIME:
                return series.getIsAnime();
        }
        throw new RuntimeException();
    }

    public enum AnimeCategory {
        ANIME, NOT_ANIME, ALL
    }
}
