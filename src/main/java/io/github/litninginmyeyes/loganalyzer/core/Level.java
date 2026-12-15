package io.github.litninginmyeyes.loganalyzer.core;

import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public enum Level {
    TRACE, DEBUG, INFO, WARN, ERROR;

    private static final Map<String, Level> BY_NAME = Map.ofEntries(
            Map.entry("trace", TRACE),
            Map.entry("debug", DEBUG),
            Map.entry("info", INFO),
            Map.entry("warn", WARN), Map.entry("warning", WARN),
            Map.entry("error", ERROR), Map.entry("err", ERROR), Map.entry("fatal", ERROR), Map.entry("critical", ERROR)
    );

    public static Optional<Level> fromRaw(String raw) {
        if (raw == null || raw.isBlank()) {
            return Optional.empty();
        }

        return Arrays.stream(raw.split("[^a-zA-Z0-9_]+"))
                .map(token -> token.toLowerCase(Locale.ROOT))
                .map(BY_NAME::get)
                .filter(level -> level != null)
                .findFirst();
    }
}
