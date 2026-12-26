package io.github.litninginmyeyes.loganalyzer.parser;

import io.github.litninginmyeyes.loganalyzer.core.Level;
import io.github.litninginmyeyes.loganalyzer.core.LogEntry;
import io.github.litninginmyeyes.loganalyzer.core.LogParseException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoField;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TextLogParser implements LogParser{

    public static final String NAME = "text";
    private static final DateTimeFormatter TS_FORMAT = new DateTimeFormatterBuilder()
            .appendPattern("yyyy-MM-dd['T'][ ]HH:mm:ss")
            .appendFraction(ChronoField.NANO_OF_SECOND, 0, 9, true)
            .toFormatter();

    private static final Pattern PATTERN = Pattern.compile(
            "^(?<ts>\\d{4}-\\d{2}-\\d{2}[T ]\\d{2}:\\d{2}:\\d{2}(?:\\.\\d{1,9})?)\\s+" +
            "\\[(?<thread>[^\\]]*)\\]\\s+" +
            "(?<level>[A-Za-z]{3,9})\\s+" +
            "(?<logger>\\S+)\\s+-\\s+" +
            "(?<message>.*)$"
    );

    @Override
    public boolean supports(String line){
        return line != null && PATTERN.matcher(line).matches();
    }

    @Override
    public Optional<LogEntry> parse(String line) throws LogParseException{

        if (line == null) { throw new LogParseException("Line is null"); }

        Matcher matcher = PATTERN.matcher(line);

        if (!matcher.matches()) { throw new LogParseException("Line does not match text log format"); }

        LocalDateTime ts;
        try {
            ts = LocalDateTime.parse(matcher.group("ts"), TS_FORMAT);
        }
        catch (DateTimeParseException e) { throw new LogParseException("Invalid timestamp", e); }
        Optional<Level> level = Level.fromRaw(matcher.group("level"));
        if (level.isEmpty()) { return Optional.empty(); }
        String thread = matcher.group("thread");
        String logger = matcher.group("logger");
        String message = matcher.group("message");

        return Optional.of( new LogEntry(ts, level.get(), logger, thread, message));
    }

    @Override
    public String name(){
        return NAME;
    }
}
