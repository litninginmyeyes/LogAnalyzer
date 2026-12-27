package io.github.litninginmyeyes.loganalyzer.core;

import java.time.LocalDateTime;

public record LogEntry(LocalDateTime ts, Level level, String logger, String thread, String message){

    public static final LocalDateTime UNKNOWN_TS = LocalDateTime.MIN;
    public static final String UNKNOWN_MESSAGE = "<unknown>";
    public static final String UNKNOWN_LOGGER = "<unknown>";
    public static final String UNKNOWN_THREAD = "<unknown>";

    public LogEntry{
        ts = ts != null ? ts : UNKNOWN_TS;
        logger = logger != null ? logger : UNKNOWN_LOGGER;
        thread = thread != null ? thread : UNKNOWN_THREAD;
        message = message != null ? message : UNKNOWN_MESSAGE;
    }
}
