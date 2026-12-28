package io.github.litninginmyeyes.loganalyzer.cli;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Consumer;

public class LogFileReader {

    public record NumberedLine(Path source, long number, String text){}

    public void read(Path path, Consumer<NumberedLine> sink) throws IOException {

        try(BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)){
            long numberLine = 0;
            String text;
            Path source = path.normalize();

            while((text = reader.readLine()) != null){
                numberLine++;
                if(text.isBlank()) { continue; }
                sink.accept(new NumberedLine(source, numberLine, text));
            }
        }
    }
}
