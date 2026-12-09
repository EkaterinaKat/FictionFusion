package org.katyshevtseva.fictionfusion.core.image;

import com.katyshevtseva.image.ImageContainer;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Фабрика контейнеров картинок с кэшированием самой картинки.
 * <p>
 * ImageContainerCache из KikiLib кэширует только контейнер: его getImage() при каждом вызове
 * заново читает файл и декодирует картинку на UI-потоке. Здесь картинка декодируется один раз
 * и переиспользуется, поэтому повторное открытие подраздела не декодирует всё заново.
 */
public final class ImageContainerFactory {
    //ограничение, чтобы кэш не удерживал в памяти картинки всего приложения
    private static final int MAX_ENTRIES = 300;

    private static final Map<String, ImageContainer> CACHE =
            Collections.synchronizedMap(new LinkedHashMap<>(16, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, ImageContainer> eldest) {
                    return size() > MAX_ENTRIES;
                }
            });

    private ImageContainerFactory() {
    }

    public static ImageContainer getImageContainer(String location, String fileName, double width) {
        String fullPath = location + fileName;
        String key = fullPath + "|" + width;

        ImageContainer container = CACHE.get(key);
        if (container == null) {
            container = new CachedImageContainer(fullPath, fileName, width);
            CACHE.put(key, container);
        }
        return container;
    }
}
