# FictionFusion

Десктоп-приложение на JavaFX (JDK 21, JavaFX 21.0.13, Maven, Hibernate 5.6, PostgreSQL).
Перенесено из проекта KikiNotebook: учёт фильмов, сериалов, музыки и книг.

## Структура

- `src/main/java/org/katyshevtseva/fictionfusion` — код приложения:
  - `Main` — точка входа (намеренно не наследует `Application`, см. ниже);
  - `FictionFusionApp` — класс приложения JavaFX;
  - `core` — сервисы, модели и `Dao`;
  - `view` — контроллеры по разделам (films, music, series, books).
- `src/main/resources` — `fxml/`, `css/style.css`, `images/`, `hibernate.cfg.xml`, `config.ini`, `log4j.properties`.
- `pom.xml` — зависимости, запуск и профиль `exe` для упаковки.

Проект **не модульный**: `module-info.java` удалён, всё собирается на classpath.
Это сделано намеренно — Hibernate, FXML и библиотека KikiLib активно используют рефлексию,
и в модульном режиме потребовали бы десятки `opens`.

## Запуск из среды разработки

Открой проект в IntelliJ IDEA как Maven-проект, дождись импорта и запусти `Main`
(Run → Run 'Main'). Дополнительных VM-опций не нужно: JavaFX лежит на classpath.

Из консоли:

    mvn javafx:run

`Main` не наследует `Application` специально: если главный класс наследует `Application`,
а JavaFX при этом лежит на classpath, JDK отказывается запускать приложение
("JavaFX runtime components are missing"). Поэтому запуск делегируется `FictionFusionApp`.
В логе будет предупреждение `Unsupported JavaFX configuration: classes were loaded from 'unnamed module'` —
это ожидаемо для classpath-режима.

## Сборка exe

Нужен **JDK 21** (не JRE): сборка использует `jpackage` из `${java.home}`.

    mvn clean -Pexe package

Готовый файл:

    target/dist/FictionFusion/FictionFusion.exe

`clean` обязателен при повторной сборке: `jpackage` не умеет перезаписывать
уже существующий `target/dist/FictionFusion` и завершится ошибкой.

Папку `target/dist/FictionFusion` нужно копировать целиком — внутри встроенная JRE
и все зависимости, поэтому на целевой машине Java не требуется.
Сборка портативная (тип `app-image`), без установщика: для инсталлятора `.exe`/`.msi`
нужен WiX Toolset, тогда в профиле `exe` меняется `--type`.

## Конфигурация

- `src/main/resources/hibernate.cfg.xml` — подключение к PostgreSQL и список сущностей.
  Читается **из classpath** (внутри jar), поэтому работает и в exe. Путь можно переопределить
  системным свойством `-Dkiki.hibernate.config=/путь/к/файлу.cfg.xml`.
- `src/main/resources/config.ini` — пути к иконке и CSS. Библиотека ищет файл сначала рядом
  с приложением, потом в classpath; если не найдёт — приложение запустится без иконки и стилей.
- `src/main/resources/log4j.properties` — логирование. Файловый лог пишется в `application.log`
  в текущей рабочей папке (для exe — рядом с ним).

## Зависимость от KikiLib

Проект зависит от `com.katyshevtseva:KikiLib:2.0` — это локальная библиотека, её нет
в Maven Central. Она должна быть установлена в локальный репозиторий:

    cd ../KikiLib
    mvn install

В KikiLib 2.0 пакет `com.katyshevtseva.hibernate` (под Hibernate 3) заменён на
`com.katyshevtseva.hibernate5` (под Hibernate 5.6). Оба варианта в одном артефакте
собрать нельзя, поэтому версия поднята до 2.0 — KikiLib 1.0 остаётся в репозитории
без изменений для других проектов.

## Важно

- **БД нужна на старте**: приложение сразу открывает первую секцию (Films → Lists),
  поэтому без доступной PostgreSQL окно не появится — приложение упадёт с ошибкой подключения.
- В `hibernate.cfg.xml` лежат логин и пароль от БД в открытом виде. Если репозиторий
  куда-то попадёт, пароль стоит сменить или вынести в переменные окружения.
- `Dao` использует устаревший `org.hibernate.Criteria` API — в Hibernate 5.6 он ещё работает,
  но помечен как deprecated. На Hibernate 6 придётся переписывать на JPA Criteria.
- `hbm2ddl.auto=update` при первом запуске на новой БД создаст схему сама.
