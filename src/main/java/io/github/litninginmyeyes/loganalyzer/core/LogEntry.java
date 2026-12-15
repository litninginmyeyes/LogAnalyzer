package io.github.litninginmyeyes.loganalyzer.core;

import java.time.LocalDateTime;

public record LogEntry(LocalDateTime ts, Level level, String logger, String thread, String message){
    public LogEntry{
        ts = ts != null ? ts : LocalDateTime.MIN;
        logger = logger != null ? logger : "-";
        thread = thread != null ? thread : "-";
        message = message != null ? message : "-";
    }
}
