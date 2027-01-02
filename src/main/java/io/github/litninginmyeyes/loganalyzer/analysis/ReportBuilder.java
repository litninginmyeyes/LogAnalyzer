package io.github.litninginmyeyes.loganalyzer.analysis;

import java.io.PrintStream;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.TreeMap;

public class ReportBuilder {

    private final PrintStream out;

    public ReportBuilder(PrintStream out){
        this.out = out;
    }

    public void print(LogReport report, int top){
        if (report == null) { out.println("report is null"); return; }

        printSummary(report);
        out.println("-".repeat(80));
        printErrors(report, top);
        out.println("-".repeat(80));
        printPerHour(report);
        out.println("-".repeat(80));
        printUnrecognized(report);
        out.println("-".repeat(80));
        printBroken(report);
    }

    private void printSummary(LogReport report){

        report.getByLevel().forEach((level, count) ->
                out.println(level + ": " + count));
    }

    private void printErrors(LogReport report, int top){

        if (top <= 0) { out.println("invalid --top value:" + top); return; }
        report.getErrorCounts().entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed()).limit(top)
                .forEach((entry) -> out.println(entry.getKey() + ": " + entry.getValue()));
    }

    private void printPerHour(LogReport report){

        Map<LocalDateTime, Long> perHour = new TreeMap<>(report.getPerHour());

        perHour.entrySet().stream()
                .forEach((entry) -> out.println(entry.getKey() + ": " + entry.getValue()));
    }

    private void printBroken(LogReport report){

        report.getBrokenLinesBySource().entrySet().stream()
                .forEach((entry) -> out.println("broken lines in: "  + entry.getKey().getFileName().toString() + ":" + entry.getValue()));

        out.println("Total broken lines: " + report.getBrokenLines());
    }

    private void printUnrecognized(LogReport report){

        report.getUnrecognizedLinesBySource().entrySet().stream()
                .forEach((entry) -> out.println("unrecognized lines in: " + entry.getKey().getFileName().toString() + ":" + entry.getValue()));

        out.println("Total unrecognized lines: " + report.getUnrecognizedLines());
    }
}
