package ru.yandex.practicum.sleeptracker.functions;

import ru.yandex.practicum.sleeptracker.model.SleepingSession;
import ru.yandex.practicum.sleeptracker.enums.*;
import ru.yandex.practicum.sleeptracker.result.SleepAnalysisResult;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public class SleeplessNightsFunction implements Function<List<SleepingSession>, SleepAnalysisResult> {

    private static final LocalTime NIGHT_START = LocalTime.of(0, 0);
    private static final LocalTime NIGHT_END = LocalTime.of(6, 0);

    @Override
    public SleepAnalysisResult apply(List<SleepingSession> sessions) {
        if (sessions.isEmpty()) {
            return new SleepAnalysisResult("Количество бессонных ночей", 0L);
        }

        Set<LocalDate> nightsWithSleep = sessions.stream()
                .filter(this::isNightSleep)
                .flatMap(session -> getNightDates(session).stream())
                .collect(Collectors.toSet());

        if (nightsWithSleep.isEmpty()) {
            LocalDate firstDate = sessions.stream()
                    .map(s -> s.getSleepStart().toLocalDate())
                    .min(LocalDate::compareTo)
                    .orElseThrow();

            LocalDate lastDate = sessions.stream()
                    .map(s -> s.getSleepEnd().toLocalDate())
                    .max(LocalDate::compareTo)
                    .orElseThrow();

            long totalNights = ChronoUnit.DAYS.between(firstDate, lastDate);
            return new SleepAnalysisResult("Количество бессонных ночей", totalNights);
        }

        LocalDate firstNightWithSleep = nightsWithSleep.stream()
                .min(LocalDate::compareTo)
                .orElseThrow();

        LocalDate lastNightWithSleep = nightsWithSleep.stream()
                .max(LocalDate::compareTo)
                .orElseThrow();

        if (firstNightWithSleep.equals(lastNightWithSleep)) {
            return new SleepAnalysisResult("Количество бессонных ночей", 0L);
        }

        long totalNights = ChronoUnit.DAYS.between(firstNightWithSleep, lastNightWithSleep) + 1;

        long sleeplessNights = totalNights - nightsWithSleep.size();

        return new SleepAnalysisResult("Количество бессонных ночей",
                Math.max(0, sleeplessNights));
    }

    private Set<LocalDate> getNightDates(SleepingSession session) {
        LocalDate startDate = session.getSleepStart().toLocalDate();
        LocalDate endDate = session.getSleepEnd().toLocalDate();
        LocalTime startTime = session.getSleepStart().toLocalTime();
        LocalTime endTime = session.getSleepEnd().toLocalTime();

        if (startDate.equals(endDate)) {

            if (startTime.isBefore(NIGHT_END)) {
                return Set.of(startDate.minusDays(1));
            }

            return Set.of(startDate);
        }

        long daysBetween = ChronoUnit.DAYS.between(startDate, endDate);

        // Генерируем все даты БЕЗ while цикла
        return java.util.stream.LongStream.range(0, daysBetween)
                .mapToObj(startDate::plusDays)
                .collect(Collectors.toSet());
    }

    private boolean isNightSleep(SleepingSession session) {
        LocalDate startDate = session.getSleepStart().toLocalDate();
        LocalDate endDate = session.getSleepEnd().toLocalDate();
        LocalTime startTime = session.getSleepStart().toLocalTime();
        LocalTime endTime = session.getSleepEnd().toLocalTime();

        if (!startDate.equals(endDate)) {
            return true;
        }

        if (startTime.isBefore(NIGHT_END)) {
            return true;
        }

        if (endTime.isBefore(NIGHT_END) || endTime.equals(LocalTime.of(0, 0))) {
            return true;
        }

        return false;
    }
}