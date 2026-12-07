package org.katyshevtseva.fictionfusion.core.games;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Ключ Steam Web API и SteamID64.
 * <p>
 * Хранятся в файле {@value #FILE_NAME} в корне проекта (рабочей папке приложения).
 * Файл добавлен в {@code .gitignore}, поэтому ключ не попадает в репозиторий.
 * Путь можно переопределить системным свойством {@value #CONFIG_PATH_PROPERTY}.
 */
public class SteamConfig {
    public static final String FILE_NAME = "steam.properties";
    public static final String CONFIG_PATH_PROPERTY = "kiki.steam.config";

    private static final String API_KEY_PROPERTY = "steam.api.key";
    private static final String STEAM_ID_PROPERTY = "steam.id";

    public static String getApiKey() {
        return get(API_KEY_PROPERTY);
    }

    public static String getSteamId() {
        return get(STEAM_ID_PROPERTY);
    }

    public static boolean isConfigured() {
        return getApiKey() != null && getSteamId() != null;
    }

    public static void validate() {
        if (!isConfigured()) {
            throw new IllegalStateException("Не задан ключ или SteamID. Заполни файл " + getConfigFile()
                    + " (образец: steam.properties.example)");
        }
        if (!getSteamId().matches("\\d+")) {
            throw new IllegalStateException("steam.id должен быть числом (SteamID64), сейчас: " + getSteamId());
        }
    }

    public static Path getConfigFile() {
        String customPath = System.getProperty(CONFIG_PATH_PROPERTY);
        if (customPath != null && !customPath.isBlank()) {
            return Paths.get(customPath.trim());
        }

        return Paths.get(System.getProperty("user.dir"), FILE_NAME);
    }

    private static String get(String key) {
        String value = readProperties().getProperty(key);
        if (value == null) {
            return null;
        }
        value = value.trim();
        return value.isEmpty() ? null : value;
    }

    private static Properties readProperties() {
        Properties properties = new Properties();
        Path file = getConfigFile();
        if (Files.exists(file)) {
            try (InputStream inputStream = Files.newInputStream(file)) {
                properties.load(inputStream);
            } catch (Exception e) {
                throw new RuntimeException("Не удалось прочитать файл " + file, e);
            }
        }
        return properties;
    }
}
