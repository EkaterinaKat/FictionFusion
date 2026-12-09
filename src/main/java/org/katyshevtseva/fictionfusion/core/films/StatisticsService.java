package org.katyshevtseva.fictionfusion.core.films;

import com.katyshevtseva.date.DateUtils;
import org.katyshevtseva.fictionfusion.core.Dao;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class StatisticsService {

    public static Map<Integer, Integer> getYearFilmCountMap() {
        //подсчёт по годам делает БД, раньше в приложение выгружались все фильмы
        Map<Integer, Integer> countsByYear = new HashMap<>();
        Integer firstYear = null;

        for (Object[] row : Dao.getFilmCountByYear()) {
            if (row[0] == null) {
                //фильмы без года в статистику не попадают
                continue;
            }
            int year = ((Number) row[0]).intValue();
            int count = ((Number) row[1]).intValue();
            countsByYear.merge(year, count, Integer::sum);
            if (firstYear == null || year < firstYear) {
                firstYear = year;
            }
        }

        Map<Integer, Integer> map = new HashMap<>();
        int currentYear = DateUtils.getYearDateBelongsTo(new Date());
        if (firstYear != null) {
            for (int i = firstYear; i <= currentYear; i++) {
                map.put(i, 0);
            }
        }
        map.putAll(countsByYear);

        return map;
    }
}
