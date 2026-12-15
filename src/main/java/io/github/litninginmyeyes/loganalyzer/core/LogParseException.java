package io.github.litninginmyeyes.loganalyzer.core;

public class LogParseException extends Exception {

    public LogParseException(String message){
        super(message);
    }

    public LogParseException(String message, Throwable cause){
        super(message, cause);
    }
}
