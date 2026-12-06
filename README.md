# FictionFusion

Минимальное JavaFX-приложение (JDK 21, JavaFX 21.0.13, Maven).

## Структура

- `src/main/java/org/katyshevtseva/fictionfusion/Main.java` — точка входа, окно приложения.
- `src/main/java/module-info.java` — модуль `org.katyshevtseva.fictionfusion`, требует `javafx.controls`.
- `pom.xml` — зависимости, запуск и профиль `exe` для упаковки.

## Запуск из среды разработки

Открой проект в IntelliJ IDEA как Maven-проект, дождись импорта и запусти `Main`
(Run → Run 'Main').

Из консоли:

```
mvn javafx:run
```

## Сборка exe

Нужен **JDK 21** (не JRE): сборка использует `jpackage` из `${java.home}`.

```
mvn -Pexe package
```

Готовый файл:

```
target/dist/FictionFusion/FictionFusion.exe
```

Папку `target/dist/FictionFusion` нужно копировать целиком — внутри встроенная JRE
и JavaFX, поэтому на целевой машине Java не требуется. Размер папки — около 91 МБ.

Проверено: `mvn -B -Pexe package` завершается со статусом `BUILD SUCCESS`,
запущенный `FictionFusion.exe` открывает окно с заголовком `FictionFusion`.

### Важно

- Если Maven запускается из IntelliJ IDEA, проверь, что в
  Settings → Build Tools → Maven → Runner выбран JDK 21. Иначе `jpackage` возьмётся
  из другого JDK и результат сборки может отличаться от проверенного.
- Сборка портативная (тип `app-image`), без установщика. Для инсталлятора `.exe`/`.msi`
  нужен WiX Toolset — тогда в профиле `exe` меняется `--type` на `exe` или `msi`.
- Иконка не задана, используется стандартная. Чтобы задать свою, добавь в профиль `exe`
  аргументы `--icon <путь к .ico>`.
- Артефакты сборки лежат в `target/`, который добавлен в `.gitignore`.
