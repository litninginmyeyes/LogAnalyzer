import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;
import java.util.Optional;
import java.util.regex.Pattern;

public class JsonLogParser implements LogParser{

    public static final String NAME = "json";

    @Override
    public boolean supports(String line){
        if (line == null) { return false; }
        String s = line.strip();
        return s.startsWith("{") && s.endsWith("}");
    }

    @Override
    public Optional<LogEntry> parse(String line) throws LogParseException{
        return Optional.empty();
    }
}
