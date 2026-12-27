package io.github.litninginmyeyes.loganalyzer.analysis;

import io.github.litninginmyeyes.loganalyzer.core.Level;
import io.github.litninginmyeyes.loganalyzer.core.LogEntry;
import io.github.litninginmyeyes.loganalyzer.core.LogParseException;
import io.github.litninginmyeyes.loganalyzer.parser.LogParser;
import io.github.litninginmyeyes.loganalyzer.parser.LogParserRegistry;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import static io.github.litninginmyeyes.loganalyzer.core.LogEntry.UNKNOWN_MESSAGE;

public class LogAnalyzer {

    private final LinkedHashMap<Level, Long> byLevel = new LinkedHashMap<>();
    private final LinkedHashMap<String, Long> errorCounts = new LinkedHashMap<>();
    private final LinkedHashMap<LocalDateTime, Long> perHour = new LinkedHashMap<>();
    private long brokenLines = 0;
    private long unrecognizedLines = 0;
    private Optional<LogParser> fixedParser = Optional.empty();
    private final LogParserRegistry registry;

    public LogAnalyzer(LogParserRegistry registry){
        this.registry = registry;
    }

    public LogAnalyzer(LogParser parser){
        this.fixedParser = Optional.of(Objects.requireNonNull(parser));
        this.registry = null;
    }

    void accept(String line){
        Optional<LogParser> parser = fixedParser;
        if (parser.isEmpty()){
            parser = registry.resolve(line);
        }

        if (parser.isEmpty()) {
            unrecognizedLines++;
            return;
        }

        try{
            Optional<LogEntry> entry = parser.get().parse(line);
            if (entry.isEmpty()){
                unrecognizedLines++;
                return;
            }
            accumulate(entry.get());
        }
        catch(LogParseException e){
            brokenLines++;
        }
    }

    private void accumulate(LogEntry entry){
        byLevel.merge(entry.level(), 1L, Long::sum);
        perHour.merge(entry.ts(), 1L, Long::sum);

        if (!UNKNOWN_MESSAGE.equals(entry.message())){
            errorCounts.merge(entry.message(), 1L, Long::sum);
        }
    }

    public LogReport toReport(){
        return new LogReport(Map.copyOf(byLevel), Map.copyOf(errorCounts), Map.copyOf(perHour), brokenLines, unrecognizedLines);
    }
}
