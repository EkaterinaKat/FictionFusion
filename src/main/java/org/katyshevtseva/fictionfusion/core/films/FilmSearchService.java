package org.katyshevtseva.fictionfusion.core.films;

import org.katyshevtseva.fictionfusion.core.films.web.FilmSearchEngine;
import org.katyshevtseva.fictionfusion.core.films.web.model.FilmResponse;

import java.util.List;

public class FilmSearchService {

    public static List<FilmResponse> search(String str) throws Exception {
        return FilmSearchEngine.findByTitle(str).getDocs();
    }
}
