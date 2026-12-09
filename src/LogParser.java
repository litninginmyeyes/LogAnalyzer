import java.util.Optional;

public interface LogParser {
    boolean supports(String line);
    Optional<LogEntry> parse(String line) throws LogParseException;
}
