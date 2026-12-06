package org.katyshevtseva.fictionfusion.other;

import org.katyshevtseva.fictionfusion.core.Dao;
import org.katyshevtseva.fictionfusion.core.films.ActorFileManager;
import org.katyshevtseva.fictionfusion.core.films.model.Actor;
import org.katyshevtseva.fictionfusion.core.films.web.ImageUrlFixer;
import com.katyshevtseva.web.ImageDownloader;

import java.util.ArrayList;
import java.util.List;

import static org.katyshevtseva.fictionfusion.core.films.ActorFileManager.ACTORS_IMAGE_LOCATION;
import static org.katyshevtseva.fictionfusion.core.films.ActorFileManager.formImageFileName;

/**
 * ВРЕМЕННЫЙ класс. Проходит по всем актёрам в базе и загружает фото тем,
 * кому оно положено по правилу из AdditionalInfoService (больше одной роли),
 * но файла в папке ACTORS_IMAGE_LOCATION нет. Запускать через main, потом удалить.
 */
public class TempActorPhotoReloader {

    public static void main(String[] args) {
        List<Actor> actors = Dao.getAllActors();
        int alreadyHave = 0, notNeeded = 0, loaded = 0;
        List<String> noUrl = new ArrayList<>();
        List<String> failed = new ArrayList<>();

        System.out.println("Всего актёров: " + actors.size());

        for (Actor actor : actors) {
            // сначала дешёвая проверка файла, чтобы не грузить роли лишний раз
            if (ActorFileManager.actorHasPhoto(actor)) {
                alreadyHave++;
                continue;
            }

            // то же правило, что в AdditionalInfoService.loadPhotoIfNeeded
            Actor refreshed = Dao.getRefreshed(actor);
            if (refreshed.getRoles().size() <= 1) {
                notNeeded++;
                continue;
            }

            String description = actor.getKpId() + " " + actor.getNameNonNull()
                    + " (ролей: " + refreshed.getRoles().size() + ")";

            if (actor.getPhotoUrl() == null) {
                noUrl.add(description);
                continue;
            }

            String url = ImageUrlFixer.fix(actor.getPhotoUrl());
            try {
                ImageDownloader.download(ACTORS_IMAGE_LOCATION, formImageFileName(actor), url);
                loaded++;
                System.out.println("OK      " + description);
            } catch (Exception e) {
                failed.add(description + " | " + url + " | " + e.getMessage());
                System.out.println("ОШИБКА  " + description + " | " + e.getMessage());
            }
        }

        System.out.println();
        System.out.println("===== Итог =====");
        System.out.println("Фото уже было:          " + alreadyHave);
        System.out.println("Фото не нужно (1 роль): " + notNeeded);
        System.out.println("Загружено:              " + loaded);
        System.out.println("Нет ссылки:             " + noUrl.size());
        System.out.println("Ошибка загрузки:        " + failed.size());

        if (!noUrl.isEmpty()) {
            System.out.println("\n--- Нет ссылки на фото ---");
            noUrl.forEach(System.out::println);
        }
        if (!failed.isEmpty()) {
            System.out.println("\n--- Не удалось загрузить ---");
            failed.forEach(System.out::println);
        }

        System.exit(0);
    }
}
