package io.github.litninginmyeyes.loganalyzer.cli;

import java.nio.file.Path;
import java.util.Locale;

public class CliArgs {

    private static final int DEFAULT_TOP = 10;
    private static final String DEFAULT_INPUT_FORMAT = "auto";

    private final Path root;
    private final String inputFormat;
    private final int top;

    private CliArgs(Path dir, String inputFormat, int top){
        this.root = dir;
        this.inputFormat = inputFormat;
        this.top = top;
    }

    public static CliArgs parse(String[] args){

        Path root = null;
        String format = DEFAULT_INPUT_FORMAT;
        int top = DEFAULT_TOP;

        for (int i = 0; i < args.length; i++){
            String arg = args[i];

            switch(arg){
                case "--dir" -> {
                    requireValue(args, i);
                    root = Path.of(args[++i]);
                }
                case "--input-format" -> {
                    requireValue(args, i);
                    String rawFormat = args[++i].toLowerCase(Locale.ROOT);
                    switch(rawFormat){
                        case "auto", "text", "json" -> { format = rawFormat; }
                        default -> throw new IllegalArgumentException("invalid --input-format: " + rawFormat + " expected auto, text or json");
                    }
                }
                case "--top" -> {
                    requireValue(args, i);
                    String rawTop = args[++i];
                    try{
                        top = Integer.parseInt(rawTop);
                    }
                    catch(NumberFormatException e){
                        throw new IllegalArgumentException("invalid --top value: " + rawTop + " expected number", e);
                    }
                    if (top <= 0) { throw new IllegalArgumentException("invalid --top value: " + top + " must be > 0"); }
                }
                default -> throw new IllegalArgumentException("unknown option: " + args[i]);
            }
        }

        if (root == null) { throw new IllegalArgumentException("--dir is required"); }

        return new CliArgs(root, format, top);
    }

    private static void requireValue(String[] args, int index){
        if (index + 1 >= args.length) { throw new IllegalArgumentException("missing value for " + args[index]); }
    }

    public Path getRoot() {
        return root;
    }

    public String getInputFormat() {
        return inputFormat;
    }

    public int getTop() {
        return top;
    }
}
