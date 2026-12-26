package io.github.litninginmyeyes.loganalyzer.analysis;

import io.github.litninginmyeyes.loganalyzer.core.Level;

import java.time.LocalDateTime;
import java.util.*;

public class LogReport {

    private final Map<Level, Long> byLevel;
    private final Map<String, Long> errorCounts;
    private final Map<LocalDateTime, Long> perHour;
    private final long brokenLines;
    private final long unrecognizedLines;

    public LogReport(Map<Level, Long> byLevel, Map<String, Long> errorCounts, Map<LocalDateTime, Long> perHour,
                     long brokenLines, long unrecognizedLines){
        this.byLevel = Collections.unmodifiableMap(new LinkedHashMap<>(byLevel));
        this.errorCounts = Collections.unmodifiableMap(new LinkedHashMap<>(errorCounts));
        this.perHour = Collections.unmodifiableMap(new LinkedHashMap<>(perHour));
        this.brokenLines = brokenLines;
        this.unrecognizedLines = unrecognizedLines;
    }

    public LogReport(){
        this(Map.of(), Map.of(), Map.of(), 0L, 0L);
    }

    public LogReport merge(LogReport other){
        Map<Level, Long> mergerByLevel = new LinkedHashMap<>(this.byLevel);

        other.byLevel.forEach((key, value) ->
                mergerByLevel.merge(key, value, Long::sum));

        Map<String, Long> mergerErrorCounts = new LinkedHashMap<>(this.errorCounts);

        other.errorCounts.forEach((key, value) ->
                mergerErrorCounts.merge(key, value, Long::sum));

        Map<LocalDateTime, Long> mergerPerHour = new LinkedHashMap<>(this.perHour);

        other.perHour.forEach((key, value) ->
                mergerPerHour.merge(key, value, Long::sum));

        long mergerBrokenLines = this.brokenLines + other.brokenLines;
        long mergerUnrecognizedLines = this.unrecognizedLines + other.unrecognizedLines;

        return new LogReport(mergerByLevel, mergerErrorCounts, mergerPerHour, mergerBrokenLines, mergerUnrecognizedLines);
    }

    public Map<Level, Long> getByLevel() {
        return byLevel;
    }

    public Map<String, Long> getErrorsCount() {
        return errorCounts;
    }

    public Map<LocalDateTime, Long> getPerHour() {
        return perHour;
    }

    public long getBrokenLines() {
        return brokenLines;
    }

    public long getUnrecognizedLines() {
        return unrecognizedLines;
    }
}
