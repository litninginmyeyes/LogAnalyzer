package io.github.litninginmyeyes.loganalyzer.parser;

import java.util.List;
import java.util.Optional;

public class LogParserRegistry {

    private final List<LogParser> parsers;

    public LogParserRegistry(List<LogParser> parsers){
        this.parsers = List.copyOf(parsers);
    }

    public Optional<LogParser> resolve(String line){
        for (LogParser parser: parsers){
            if (parser.supports(line)){
                return Optional.of(parser);
            }
        }
        return Optional.empty();
    }

    public LogParser byName(String name){
        if (name == null){ throw new IllegalArgumentException("Argument --input-format is not set"); }

        for (LogParser parser: parsers){
            if (parser.name().equalsIgnoreCase(name.strip())){
                return parser;
            }
        }

        throw new IllegalArgumentException("Unknown parser: " + name);
    }
}
