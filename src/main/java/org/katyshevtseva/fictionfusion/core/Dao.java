package org.katyshevtseva.fictionfusion.core;

import com.katyshevtseva.general.GeneralUtils;
import com.katyshevtseva.hibernate5.CoreDao;
import com.katyshevtseva.hibernate5.HasId;
import org.katyshevtseva.fictionfusion.core.books.model.Author;
import org.katyshevtseva.fictionfusion.core.books.model.Book;
import org.katyshevtseva.fictionfusion.core.films.model.*;
import org.katyshevtseva.fictionfusion.core.games.model.Log;
import org.katyshevtseva.fictionfusion.core.games.model.SteamGame;
import org.katyshevtseva.fictionfusion.core.games.model.SteamSync;
import org.katyshevtseva.fictionfusion.core.music.entity.Album;
import org.katyshevtseva.fictionfusion.core.music.entity.Genre;
import org.katyshevtseva.fictionfusion.core.music.entity.Singer;
import org.katyshevtseva.fictionfusion.core.series.model.Series;
import org.hibernate.Criteria;
import org.hibernate.criterion.Restrictions;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Dao {
    private static final CoreDao coreDao = new CoreDao();

    public static <T> void saveNew(T t) {
        coreDao.saveNew(t);
    }

    public static <T> void saveEdited(T t) {
        coreDao.update(t);
    }

    public static <T> void delete(T t) {
        coreDao.delete(t);
    }

    public static <T> Long saveNewAndGetId(T t) {
        return (Long) coreDao.saveNewAndGetId(t);
    }

    public static <T extends HasId> T saveNewAndGetResult(Class<T> tClass, T entity) {
        return coreDao.saveNewAndGetResult(tClass, entity);
    }

    /////////////////////////////////////////////// MUSIC ///////////////////////////////////////////////

    public static List<Album> getAllAlbum() {
        return coreDao.getAll(Album.class.getSimpleName());
    }

    public static List<Singer> getAllSinger() {
        return coreDao.getAll(Singer.class.getSimpleName());
    }

    public static List<Genre> getAllGenre() {
        return coreDao.getAll(Genre.class.getSimpleName());
    }

    /////////////////////////////////////////////// FILMS ///////////////////////////////////////////////

    public static List<Film> getAllFilms() {
        return coreDao.getAll(Film.class.getSimpleName());
    }

    public static List<FilmGenre> getAllFilmGenres() {
        return coreDao.getAll(FilmGenre.class.getSimpleName());
    }

    public static FilmGenre findFilmGenreByTitle(String title) {
        List<FilmGenre> genres = coreDao.find(FilmGenre.class, Restrictions.eq("title", title));
        if (genres.size() > 1) {
            throw new RuntimeException("Более одно жанра в бд имеют одинаковые названия");
        }
        return genres.isEmpty() ? null : genres.get(0);
    }

    public static FilmGenre saveNewGenre(FilmGenre genre) {
        return coreDao.saveNewAndGetResult(FilmGenre.class, genre);
    }

    public static Film saveNewFilm(Film film) {
        return coreDao.saveNewAndGetResult(Film.class, film);
    }

    public static Film findFilmByKpId(Long kpId) {
        List<Film> films = coreDao.find(Film.class, Restrictions.eq("kpId", kpId));
        if (films.size() > 1) {
            throw new RuntimeException("Более одно фильма в бд имеют одинаковые kpId");
        }
        return films.isEmpty() ? null : films.get(0);
    }

    /**
     * Все фильмы, у которых есть оценка, одним запросом (с фильтром по названию/году, если задан).
     */
    public static List<Film> findGradedFilms(String searchString) {
        if (GeneralUtils.isEmpty(searchString)) {
            return coreDao.find(Film.class, Restrictions.isNotNull("grade"));
        }

        String sqlString = "select * from film " +
                "where grade is not null " +
                "and (upper(title) like :search_string " +
                "or CAST(year AS varchar) like :search_string ) ; ";
        return coreDao.findByQuery(session -> session.createSQLQuery(sqlString)
                .addEntity(Film.class)
                .setParameter("search_string", "%" + searchString.toUpperCase() + "%"));
    }


    public static List<Film> findFilmsViewedInYear(int year) {
        String sqlString = "select distinct f.* from film f " +
                "join film_dates d on f.id = d.film_id " +
                "where EXTRACT(YEAR FROM d.date_)=:year ; ";
        return coreDao.findByQuery(session -> session.createSQLQuery(sqlString)
                .addEntity(Film.class)
                .setParameter("year", year));
    }

    /**
     * Годы, в которые были просмотры: distinct делает БД, все даты в приложение не выгружаются.
     */
    public static List<Integer> getYearsWithFilmViews() {
        String sqlString = "select distinct CAST(EXTRACT(YEAR FROM date_) AS int) from film_dates order by 1 ; ";
        List<Number> years = coreDao.findByQuery(session -> session.createSQLQuery(sqlString));
        List<Integer> result = new ArrayList<>();
        for (Number year : years) {
            result.add(year.intValue());
        }
        return result;
    }

    /**
     * Фильмы к просмотру одним запросом, вместе с жанрами.
     */
    public static List<Film> findFilmsToWatch() {
        return coreDao.findByQuery(session -> session.createQuery(
                        "select distinct f from Film f left join fetch f.genres where f.status in (:statuses)")
                .setParameter("statuses", Arrays.asList(FilmStatus.TO_WATCH, FilmStatus.WATCHED_AND_TO_WATCH)));
    }

    /**
     * Количество фильмов по годам: считает БД, а не приложение.
     */
    public static List<Object[]> getFilmCountByYear() {
        String sqlString = "select year, count(*) from film group by year ; ";
        return coreDao.findByQuery(session -> session.createSQLQuery(sqlString));
    }

    /**
     * Роли фильма вместе с актёрами: без join fetch на каждую роль шёл отдельный запрос.
     */
    public static List<Role> findRolesWithActors(Film film) {
        return coreDao.findByQuery(session -> session.createQuery(
                        "select r from Role r join fetch r.actor where r.film.id = :film_id")
                .setParameter("film_id", film.getId()));
    }

    /**
     * Роли актёра вместе с фильмами: без join fetch на каждую роль шёл отдельный запрос.
     */
    public static List<Role> findRolesWithFilms(Actor actor) {
        return coreDao.findByQuery(session -> session.createQuery(
                        "select r from Role r join fetch r.film where r.actor.id = :actor_id")
                .setParameter("actor_id", actor.getId()));
    }

    public static List<Trailer> findTrailers(Film film) {
        return coreDao.find(session -> {
            Criteria criteria = session.createCriteria(Trailer.class, "trailer");
            criteria.createAlias("trailer.film", "film");
            criteria.add(Restrictions.eq("film.id", film.getId()));
            return criteria;
        });
    }

    public static Actor findActorByKpId(Long kpId) {
        List<Actor> actors = coreDao.find(Actor.class, Restrictions.eq("kpId", kpId));
        if (actors.size() > 1) {
            throw new RuntimeException("Более одно актёра в бд имеют одинаковые kpId");
        }
        return actors.isEmpty() ? null : actors.get(0);
    }

    public static List<Actor> getAllActors() {
        return coreDao.getAll(Actor.class.getSimpleName());
    }

    public static void saveNewRole(Role role) {
        coreDao.saveNew(role);
        coreDao.refresh(role.getFilm());
    }

    public static Actor getRefreshed(Actor actor) {
        return coreDao.getRefreshed(Actor.class, actor);
    }

    /////////////////////////////////////////////// SERIES ///////////////////////////////////////////////
    /**
     * Все сериалы (с фильтром по названию, если задан) одним запросом: раньше запрос делался
     * отдельно на каждое состояние.
     */
    public static List<Series> findSeries(String searchString) {
        if (GeneralUtils.isEmpty(searchString)) {
            return coreDao.getAll(Series.class.getSimpleName());
        }

        String sqlString = "select * from series " +
                "where upper(title) like :search_string ; ";
        return coreDao.findByQuery(session -> session.createSQLQuery(sqlString)
                .addEntity(Series.class)
                .setParameter("search_string", "%" + searchString.toUpperCase() + "%"));
    }

    /////////////////////////////////////////////// BOOKS ///////////////////////////////////////////////
    public static List<Author> getAllAuthor() {
        return coreDao.getAll(Author.class.getSimpleName());
    }

    public static List<Author> findAuthors(String searchString) {
        String sqlString = "select distinct a.* from author a " +
                "join book b on b.author_id = a.id " +
                "where upper(a.name) like :search_string " +
                "or upper(a.surname) like :search_string " +
                "or upper(b.name) like :search_string ; ";
        return coreDao.findByQuery(session -> session.createSQLQuery(sqlString)
                .addEntity(Author.class)
                .setParameter("search_string", "%" + searchString.toUpperCase() + "%"));
    }

    /**
     * Все книги одним запросом, вместе с авторами.
     */
    public static List<Book> getAllBooks() {
        return coreDao.findByQuery(session ->
                session.createQuery("select b from Book b left join fetch b.author"));
    }

    public static List<Book> findBooks(Author author, String searchString) {
        if (GeneralUtils.isEmpty(searchString)) {
            return coreDao.find(Book.class, Restrictions.eq("author", author));
        }

        String sqlString = "select * from book " +
                "where author_id = :author_id " +
                "and upper(name) like :search_string ; ";
        return coreDao.findByQuery(session -> session.createSQLQuery(sqlString)
                .addEntity(Book.class)
                .setParameter("search_string", "%" + searchString.toUpperCase() + "%")
                .setParameter("author_id", author.getId()));
    }

    /////////////////////////////////////////////// GAMES ///////////////////////////////////////////////

    public static List<SteamGame> getAllGames() {
        return coreDao.getAll(SteamGame.class.getSimpleName());
    }

    /**
     * Игры, отмеченные как текущие.
     */
    public static List<SteamGame> getCurrentGames() {
        return coreDao.find(SteamGame.class, Restrictions.eq("current", true));
    }

    /**
     * Игры, в которые играли по семейной лицензии.
     */
    public static List<SteamGame> getFamilyGames() {
        return coreDao.find(SteamGame.class, Restrictions.eq("familyShared", true));
    }

    public static SteamGame findGameByAppId(Long appId) {
        List<SteamGame> games = coreDao.find(SteamGame.class, Restrictions.eq("appId", appId));
        if (games.size() > 1) {
            throw new RuntimeException("Более одной игры в бд имеют одинаковый appId");
        }
        return games.isEmpty() ? null : games.get(0);
    }

    /**
     * Все логи вместе с играми: без join fetch на каждый лог шёл отдельный запрос игры.
     */
    public static List<Log> getAllLogs() {
        return coreDao.findByQuery(session ->
                session.createQuery("select l from Log l left join fetch l.game"));
    }

    public static SteamSync getSteamSync() {
        List<SteamSync> syncs = coreDao.getAll(SteamSync.class.getSimpleName());
        if (syncs.size() > 1) {
            throw new RuntimeException("В бд больше одной записи о времени синхронизации");
        }
        return syncs.isEmpty() ? null : syncs.get(0);
    }
}
