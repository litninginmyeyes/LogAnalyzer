package io.github.litninginmyeyes.loganalyzer.analysis;

import io.github.litninginmyeyes.loganalyzer.core.Level;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.*;

public class LogReport {

    private final Map<Level, Long> byLevel;
    private final Map<String, Long> errorCounts;
    private final Map<LocalDateTime, Long> perHour;
    private final long brokenLines;
    private final long unrecognizedLines;
    private final Map<Path, List<Long>> unrecognizedLinesBySource;
    private final Map<Path, List<Long>> brokenLinesBySource;

    public LogReport(Map<Level, Long> byLevel, Map<String, Long> errorCounts, Map<LocalDateTime, Long> perHour,
                     long brokenLines, long unrecognizedLines, Map<Path, List<Long>> unrecognizedLinesBySource, Map<Path, List<Long>> brokenLinesBySource){
        this.byLevel = Collections.unmodifiableMap(new LinkedHashMap<>(byLevel));
        this.errorCounts = Collections.unmodifiableMap(new LinkedHashMap<>(errorCounts));
        this.perHour = Collections.unmodifiableMap(new LinkedHashMap<>(perHour));
        this.brokenLines = brokenLines;
        this.unrecognizedLines = unrecognizedLines;
        Map<Path, List<Long>> outUnrecognized = new LinkedHashMap<>();
        unrecognizedLinesBySource.forEach((p, l) -> outUnrecognized.put(p, List.copyOf(l)));
        this.unrecognizedLinesBySource = Collections.unmodifiableMap(outUnrecognized);
        Map<Path, List<Long>> outBroken = new LinkedHashMap<>();
        brokenLinesBySource.forEach((p, l) -> outBroken.put(p, List.copyOf(l)));
        this.brokenLinesBySource = Collections.unmodifiableMap(outBroken);

    }

    public LogReport(){
        this(Map.of(), Map.of(), Map.of(), 0L, 0L, Map.of(), Map.of());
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

        Map<Path, List<Long>> mergerBroken = new LinkedHashMap<>(this.brokenLinesBySource);
        other.brokenLinesBySource.forEach((p, numbers) ->
                mergerBroken.merge(p, new ArrayList<>(numbers),
                (a, b) -> { a.addAll(b); return a;}));

        Map<Path, List<Long>> mergerUnrecognized = new LinkedHashMap<>(this.unrecognizedLinesBySource);
        other.unrecognizedLinesBySource.forEach((p, numbers) ->
                mergerUnrecognized.merge(p, new ArrayList<>(numbers),
                        (a, b) -> {a.addAll(b); return a;}));

        return new LogReport(mergerByLevel, mergerErrorCounts, mergerPerHour, mergerBrokenLines, mergerUnrecognizedLines, mergerUnrecognized, mergerBroken);
    }

    public Map<Level, Long> getByLevel() {
        return byLevel;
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

    public Map<String, Long> getErrorCounts() {
        return errorCounts;
    }

    public Map<Path, List<Long>> getUnrecognizedLinesBySource() {
        return unrecognizedLinesBySource;
    }

    public Map<Path, List<Long>> getBrokenLinesBySource() {
        return brokenLinesBySource;
    }
}
