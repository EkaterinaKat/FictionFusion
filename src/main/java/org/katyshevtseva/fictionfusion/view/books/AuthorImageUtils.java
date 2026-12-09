package org.katyshevtseva.fictionfusion.view.books;

import com.katyshevtseva.image.ImageContainer;
import org.katyshevtseva.fictionfusion.core.books.model.Author;
import org.katyshevtseva.fictionfusion.core.image.ImageContainerFactory;

import java.io.File;

public class AuthorImageUtils {
    private static final String AUTHOR_IMAGE_LOCATION = "E:\\onedrive\\central_image_storage\\authors\\";

    public static ImageContainer getImageContainer(Author author) {
        return ImageContainerFactory.getImageContainer(AUTHOR_IMAGE_LOCATION, formImageFileName(author), 400);
    }

    /**
     * Проверяет наличие файла, не декодируя картинку: декодирование на каждый вызов слишком дорогое.
     */
    public static boolean hasImage(Author author) {
        return author != null && author.getId() != null
                && new File(AUTHOR_IMAGE_LOCATION + formImageFileName(author)).exists();
    }

    private static String formImageFileName(Author author) {
        return author.getId() + ".jpg";
    }
}
