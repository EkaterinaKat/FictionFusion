package org.katyshevtseva.fictionfusion.other;

import org.katyshevtseva.fictionfusion.core.Dao;
import org.katyshevtseva.fictionfusion.core.films.PosterFileManager;
import org.katyshevtseva.fictionfusion.core.films.model.Film;
import org.katyshevtseva.fictionfusion.core.films.web.ImageUrlFixer;
import com.katyshevtseva.web.ImageDownloader;

import java.util.ArrayList;
import java.util.List;

import static org.katyshevtseva.fictionfusion.core.films.PosterFileManager.FILM_IMAGE_LOCATION;
import static org.katyshevtseva.fictionfusion.core.films.PosterFileManager.formImageFileName;
import static org.katyshevtseva.fictionfusion.core.films.Service.updatePosterState;
import static org.katyshevtseva.fictionfusion.core.films.model.PosterState.*;

/**
 * ВРЕМЕННЫЙ класс. Проходит по всем фильмам в базе и загружает постеры
 * для тех, у кого нет файла в папке FILM_IMAGE_LOCATION. Запускать через main, потом удалить.
 */
public class TempPosterReloader {

    public static void main(String[] args) {
        List<Film> films = Dao.getAllFilms();
        int alreadyHave = 0, loaded = 0;
        List<String> noUrl = new ArrayList<>();
        List<String> failed = new ArrayList<>();

        System.out.println("Всего фильмов: " + films.size());

        for (Film film : films) {
            if (PosterFileManager.filmHasPoster(film)) {
                alreadyHave++;
                continue;
            }

            String description = film.getId() + " " + film.getTitle() + " (" + film.getYear() + ")";

            if (film.getPosterUrl() == null) {
                updatePosterState(film, URL_NOT_FOUND);
                noUrl.add(description);
                continue;
            }

            String url = ImageUrlFixer.fix(film.getPosterUrl());
            try {
                ImageDownloader.download(FILM_IMAGE_LOCATION, formImageFileName(film), url);
                updatePosterState(film, LOADED);
                loaded++;
                System.out.println("OK      " + description);
            } catch (Exception e) {
                updatePosterState(film, ERROR);
                failed.add(description + " | " + url + " | " + e.getMessage());
                System.out.println("ОШИБКА  " + description + " | " + e.getMessage());
            }
        }

        System.out.println();
        System.out.println("===== Итог =====");
        System.out.println("Постер уже был:  " + alreadyHave);
        System.out.println("Загружено:       " + loaded);
        System.out.println("Нет ссылки:      " + noUrl.size());
        System.out.println("Ошибка загрузки: " + failed.size());

        if (!noUrl.isEmpty()) {
            System.out.println("\n--- Нет ссылки на постер ---");
            noUrl.forEach(System.out::println);
        }
        if (!failed.isEmpty()) {
            System.out.println("\n--- Не удалось загрузить ---");
            failed.forEach(System.out::println);
        }

        System.exit(0);
    }
}
