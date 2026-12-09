package org.katyshevtseva.fictionfusion.core.films;

import com.katyshevtseva.date.DateUtils;
import com.katyshevtseva.date.Month;
import org.katyshevtseva.fictionfusion.core.Dao;
import org.katyshevtseva.fictionfusion.core.films.model.Film;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ViewingHistoryService {

    public static Integer getIndexOfCurrentYear(List<Integer> years) {
        Integer currentYear = DateUtils.getYearDateBelongsTo(new Date());
        for (int i = 0; i < years.size(); i++) {
            Integer year = years.get(i);
            if (year.equals(currentYear))
                return i;
        }
        throw new RuntimeException("Year list doesn't contain current year");
    }

    public static List<Integer> getYearsForDatePicker() {
        Stream<Integer> viewYears = Dao.getYearsWithFilmViews().stream();

        // добавляем в список текущий год чтобы он отображался даже если нет записей о просмотре
        return Stream.concat(viewYears, Stream.of(DateUtils.getYearDateBelongsTo(new Date())))
                .distinct()
                .sorted()
                .collect(Collectors.toList());

    }

    /**
     * Фильмы за год, разложенные по месяцам (от поздних к ранним).
     * Раньше на каждый месяц делался отдельный запрос за весь год и месяцы определялись
     * по полной выгрузке таблицы дат.
     */
    public static Map<Month, List<Film>> getFilmsByMonth(Integer year) {
        Map<Month, List<Film>> filmsByMonth = new EnumMap<>(Month.class);

        for (Film film : Dao.findFilmsViewedInYear(year)) {
            for (Date date : film.getDates()) {
                if (!DateUtils.getYearDateBelongsTo(date).equals(year)) {
                    continue;
                }
                List<Film> films = filmsByMonth.computeIfAbsent(Month.findByDate(date), month -> new ArrayList<>());
                //фильм с несколькими просмотрами в одном месяце показывается один раз
                if (!films.contains(film)) {
                    films.add(film);
                }
            }
        }

        List<Month> months = new ArrayList<>(filmsByMonth.keySet());
        months.sort(Comparator.comparing(Month::getIndex).reversed());

        //LinkedHashMap, а не EnumMap: EnumMap всегда отдаёт ключи по возрастанию
        Map<Month, List<Film>> sorted = new LinkedHashMap<>();
        for (Month month : months) {
            sorted.put(month, filmsByMonth.get(month));
        }
        return sorted;
    }
}
