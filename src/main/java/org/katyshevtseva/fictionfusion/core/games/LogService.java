package org.katyshevtseva.fictionfusion.core.games;

import org.katyshevtseva.fictionfusion.core.Dao;
import org.katyshevtseva.fictionfusion.core.games.model.Log;
import org.katyshevtseva.fictionfusion.core.games.model.SteamGame;

import java.util.Date;
import java.util.List;

public class LogService {
    public static List<Log> getAllLogsSortedByLastPlayed() {
        List<Log> logs = Dao.getAllLogs();
        logs.sort((first, second) -> {
            Date firstDate = first.getLastPlayed();
            Date secondDate = second.getLastPlayed();
            if (firstDate == null && secondDate == null) {
                return 0;
            }
            if (firstDate == null) {
                return 1;
            }
            if (secondDate == null) {
                return -1;
            }
            return secondDate.compareTo(firstDate);
        });
        return logs;
    }

    public static List<SteamGame> getGamesSortedByTitle() {
        List<SteamGame> games = Dao.getAllGames();
        games.sort((first, second) -> {
            String firstTitle = first.getTitle() == null ? "" : first.getTitle();
            String secondTitle = second.getTitle() == null ? "" : second.getTitle();
            return firstTitle.compareToIgnoreCase(secondTitle);
        });
        return games;
    }

    public static Log saveNewLog(SteamGame game, Date lastPlayed, Integer playtimeMinutes, String comment) {
        Log log = new Log();
        log.setGame(game);
        log.setLastPlayed(lastPlayed);
        log.setPlaytimeMinutes(playtimeMinutes);
        log.setComment(comment);
        return Dao.saveNewAndGetResult(Log.class, log);
    }

    public static void saveEditedLog(Log log, SteamGame game, Date lastPlayed, Integer playtimeMinutes,
                                     String comment) {
        log.setGame(game);
        log.setLastPlayed(lastPlayed);
        log.setPlaytimeMinutes(playtimeMinutes);
        log.setComment(comment);
        Dao.saveEdited(log);
    }
}
