package org.katyshevtseva.fictionfusion.core.films;

import com.katyshevtseva.image.ImageContainer;
import org.katyshevtseva.fictionfusion.core.films.model.Actor;
import org.katyshevtseva.fictionfusion.core.image.ImageContainerFactory;

import java.io.File;

public class ActorFileManager {
    public static final String ACTORS_IMAGE_LOCATION = "E:\\onedrive\\central_image_storage\\actors\\";

    public static ImageContainer getActorPhoto(Actor actor) {
        return ImageContainerFactory.getImageContainer(ACTORS_IMAGE_LOCATION, formImageFileName(actor), 185);
    }

    public static boolean actorHasPhoto(Actor actor) {
        File file = new File(ACTORS_IMAGE_LOCATION + formImageFileName(actor));
        return file.exists();
    }

    public static String formImageFileName(Actor actor) {
        return actor.getKpId() + ".jpg";
    }
}
