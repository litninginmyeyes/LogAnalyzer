package io.github.litninginmyeyes.loganalyzer.parser;

import io.github.litninginmyeyes.loganalyzer.core.LogEntry;
import io.github.litninginmyeyes.loganalyzer.core.LogParseException;

import java.util.Optional;

public interface LogParser {
    boolean supports(String line);
    Optional<LogEntry> parse(String line) throws LogParseException;
    String name();
}
