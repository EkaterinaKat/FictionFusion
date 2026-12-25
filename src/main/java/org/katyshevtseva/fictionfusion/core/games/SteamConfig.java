package org.katyshevtseva.fictionfusion.core.games;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;

/**
 * Ключ Steam Web API и SteamID64.
 * <p>
 * Хранятся в файле {@value #FILE_NAME}. Места поиска по убыванию приоритета:
 * <ol>
 *     <li>путь из системного свойства {@value #CONFIG_PATH_PROPERTY} — если свойство задано, файл ищется только там;</li>
 *     <li>папка рядом с exe собранного приложения и папка {@code app} внутри неё (в образе jpackage
 *     встроенная JRE лежит в {@code <app-image>/runtime}, значит сам образ — родитель этой папки;
 *     в {@code app} файл кладёт сборка {@code mvn -Pexe package});</li>
 *     <li>рабочая папка приложения ({@code user.dir}) — так файл находится при запуске из IDE и Maven.</li>
 * </ol>
 * Файл добавлен в {@code .gitignore}, поэтому ключ не попадает в репозиторий.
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
            Path file = findConfigFile();
            if (file == null) {
                throw new IllegalStateException("Не задан ключ или SteamID: файл " + FILE_NAME
                        + " не найден (образец: steam.properties.example). Создай его в одном из мест: "
                        + String.join("; ", getSearchedFiles().stream().map(Path::toString).toList())
                        + ", либо задай путь через -D" + CONFIG_PATH_PROPERTY + "=<путь к файлу>");
            }
            throw new IllegalStateException("Не задан ключ или SteamID: в файле " + file
                    + " не заполнены " + API_KEY_PROPERTY + " и/или " + STEAM_ID_PROPERTY
                    + " (образец: steam.properties.example)");
        }
        if (!getSteamId().matches("\\d+")) {
            throw new IllegalStateException("steam.id должен быть числом (SteamID64), сейчас: " + getSteamId());
        }
    }

    /**
     * Найденный файл с настройками, а если его нет — место, где его удобнее создать (первое из мест поиска).
     */
    public static Path getConfigFile() {
        Path file = findConfigFile();
        return file != null ? file : getCandidateFiles().get(0);
    }

    /**
     * Места, где ищется файл с настройками, в порядке приоритета.
     */
    public static List<Path> getSearchedFiles() {
        return getCandidateFiles();
    }

    private static Path findConfigFile() {
        for (Path candidate : getCandidateFiles()) {
            if (Files.isRegularFile(candidate)) {
                return candidate;
            }
        }
        return null;
    }

    private static List<Path> getCandidateFiles() {
        Set<Path> candidates = new LinkedHashSet<>();

        String customPath = System.getProperty(CONFIG_PATH_PROPERTY);
        if (customPath != null && !customPath.isBlank()) {
            candidates.add(Paths.get(customPath.trim()).toAbsolutePath());
            return new ArrayList<>(candidates);
        }

        Path appDir = getAppDir();
        if (appDir != null) {
            candidates.add(appDir.resolve(FILE_NAME));
            candidates.add(appDir.resolve("app").resolve(FILE_NAME));
        }
        candidates.add(Paths.get(System.getProperty("user.dir"), FILE_NAME).toAbsolutePath());

        return new ArrayList<>(candidates);
    }

    /**
     * Папка собранного приложения (рядом с exe) или {@code null}, если приложение запущено не из образа jpackage.
     */
    private static Path getAppDir() {
        String javaHome = System.getProperty("java.home");
        if (javaHome == null || javaHome.isBlank()) {
            return null;
        }
        Path appDir = Paths.get(javaHome.trim()).toAbsolutePath().getParent();
        if (appDir == null) {
            return null;
        }
        boolean packagedApp = Files.isDirectory(appDir.resolve("app")) && Files.isDirectory(appDir.resolve("runtime"));
        return packagedApp ? appDir : null;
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
        Path file = findConfigFile();
        if (file != null) {
            try (InputStream inputStream = Files.newInputStream(file)) {
                properties.load(inputStream);
            } catch (Exception e) {
                throw new RuntimeException("Не удалось прочитать файл " + file, e);
            }
        }
        return properties;
    }
}
