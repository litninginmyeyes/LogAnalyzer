package io.github.litninginmyeyes.loganalyzer.parser;

import io.github.litninginmyeyes.loganalyzer.core.LogEntry;
import io.github.litninginmyeyes.loganalyzer.core.LogParseException;

import java.util.Optional;

public class JsonLogParser implements LogParser{

    public static final String NAME = "json";

    @Override
    public boolean supports(String line){
        if (line == null) { return false; }
        String s = line.strip();
        return s.startsWith("{") && s.endsWith("}");
    }

    @Override
    public Optional<LogEntry> parse(String line) throws LogParseException {
        return Optional.empty();
    }
}
