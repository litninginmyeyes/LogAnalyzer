package io.github.litninginmyeyes.loganalyzer.parser;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.litninginmyeyes.loganalyzer.core.Level;
import io.github.litninginmyeyes.loganalyzer.core.LogEntry;
import io.github.litninginmyeyes.loganalyzer.core.LogParseException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoField;
import java.util.Optional;

import static io.github.litninginmyeyes.loganalyzer.core.Level.fromRaw;

public class JsonLogParser implements LogParser{

    public static final String NAME = "json";
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final DateTimeFormatter TS_FORMAT = new DateTimeFormatterBuilder()
            .appendPattern("yyyy-MM-dd['T'][ ]HH:mm:ss")
            .appendFraction(ChronoField.NANO_OF_SECOND, 0, 9, true)
            .toFormatter();

    @Override
    public boolean supports(String line){
        if (line == null) { return false; }
        String s = line.strip();
        if (!s.startsWith("{") || !s.endsWith("}")) { return false; }
        try{
            JsonNode root = MAPPER.readTree(line);
            return root.isObject() && root.hasNonNull("level");
        }
        catch (JsonProcessingException e){
            return false;
        }
    }

    @Override
    public Optional<LogEntry> parse(String line) throws LogParseException {
        JsonNode root;
        try {
            root = MAPPER.readTree(line);
        }
        catch (JsonProcessingException e){
            throw new LogParseException("Line does not match json log format", e);
        }

        Optional<Level> level;
        if(root.hasNonNull("level")){
            level = Level.fromRaw(root.path("level").asText(null));
            if (level.isEmpty()){
                return Optional.empty();
            }
        }
        else{
            return Optional.empty();
        }
        LocalDateTime ts;
        if (root.hasNonNull("timestamp")){
            try{
                ts = LocalDateTime.parse(root.path("timestamp").asText(null), TS_FORMAT);
            }
            catch (DateTimeParseException e){ throw new LogParseException("Invalid timestamp", e); }
        }
        else{
            ts = null;
        }
        String thread = root.path("thread").asText(null);
        String logger = root.path("logger").asText(null);
        String message = root.path("message").asText(null);

        return Optional.of(new LogEntry(ts, level.get(), logger, thread, message));
    }

    @Override
    public String name(){
        return NAME;
    }
}
