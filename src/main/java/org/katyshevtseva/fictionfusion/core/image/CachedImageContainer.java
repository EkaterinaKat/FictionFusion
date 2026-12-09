package org.katyshevtseva.fictionfusion.core.image;

import com.katyshevtseva.fx.FxImageCreationUtil;
import com.katyshevtseva.image.ImageContainer;
import javafx.scene.image.Image;

/**
 * Контейнер, который декодирует картинку один раз и дальше отдаёт её же.
 */
public class CachedImageContainer implements ImageContainer {
    private final String fullPath;
    private final String fileName;
    private final double width;

    private volatile Image image;

    public CachedImageContainer(String fullPath, String fileName, double width) {
        this.fullPath = fullPath;
        this.fileName = fileName;
        this.width = width;
    }

    @Override
    public Image getImage() {
        Image cached = image;
        if (cached == null) {
            synchronized (this) {
                cached = image;
                if (cached == null) {
                    cached = FxImageCreationUtil.getImageByAbsolutePath(fullPath, width, false);
                    //отсутствующие и битые картинки не кэшируем: файл может появиться позже
                    if (cached != null && !cached.isError()) {
                        image = cached;
                    }
                }
            }
        }
        return cached;
    }

    @Override
    public String getPath() {
        return fullPath;
    }

    @Override
    public String getFileName() {
        return fileName;
    }
}
