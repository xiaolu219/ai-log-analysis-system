package com.example.ailog.module.file.utils;

import com.example.ailog.module.record.entity.LogRecord;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class LogParseUtils {

    private static final Pattern START_LINE_PATTERN = Pattern.compile(
            "^(\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}(?:\\.\\d{3})?)\\s+" +
                    "(INFO|WARN|ERROR|DEBUG|TRACE)\\s+.*?\\s+---\\s+\\[(.*?)]\\s+([\\w.$]+)\\s*:\\s*(.*)$");

    private static final Pattern TRACE_ID_PATTERN = Pattern.compile("(?:traceId|trace_id|tid)[=:]\\s*([\\w-]+)");
    private static final Pattern EXCEPTION_TYPE_PATTERN = Pattern.compile("([\\w.$]+Exception|[\\w.$]+Error)");
    private static final DateTimeFormatter TIME_FORMATTER_MS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
    private static final DateTimeFormatter TIME_FORMATTER_SEC = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private LogParseUtils() {
    }

    public static List<LogRecord> parseStrictRecords(List<String> lines) {
        List<String> blocks = groupLogBlocks(lines);
        List<LogRecord> records = new ArrayList<>();
        for (String block : blocks) {
            LogRecord record = parseBlock(block);
            if (record != null) {
                records.add(record);
            }
        }
        return records;
    }

    public static List<LogRecord> parseFallbackRecords(List<String> lines) {
        List<LogRecord> records = new ArrayList<>();
        for (String line : lines) {
            if (line == null || line.trim().isEmpty()) {
                continue;
            }
            LogRecord record = new LogRecord();
            record.setContent(line);
            record.setLogLevel(guessLogLevel(line));
            records.add(record);
        }
        return records;
    }

    public static List<String> groupLogBlocks(List<String> lines) {
        List<String> blocks = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (String line : lines) {
            if (isStartLine(line) && current.length() > 0) {
                blocks.add(current.toString());
                current.setLength(0);
            }
            if (current.length() > 0) {
                current.append(System.lineSeparator());
            }
            current.append(line);
        }
        if (current.length() > 0) {
            blocks.add(current.toString());
        }
        return blocks;
    }

    public static LogRecord parseBlock(String block) {
        String[] split = block.split("\\R", 2);
        String firstLine = split[0];
        Matcher matcher = START_LINE_PATTERN.matcher(firstLine);
        if (!matcher.find()) {
            return null;
        }

        LogRecord record = new LogRecord();
        record.setLogTime(parseTime(matcher.group(1)));
        record.setLogLevel(matcher.group(2));
        record.setThreadName(matcher.group(3));
        record.setLoggerName(matcher.group(4));
        record.setContent(matcher.group(5));
        record.setStackTrace(split.length > 1 ? split[1] : null);

        Matcher traceMatcher = TRACE_ID_PATTERN.matcher(block);
        if (traceMatcher.find()) {
            record.setTraceId(traceMatcher.group(1));
        }

        Matcher exceptionMatcher = EXCEPTION_TYPE_PATTERN.matcher(block);
        if (exceptionMatcher.find()) {
            record.setExceptionType(exceptionMatcher.group(1));
        }
        return record;
    }

    public static boolean isStartLine(String line) {
        return START_LINE_PATTERN.matcher(line).find();
    }

    private static LocalDateTime parseTime(String text) {
        if (text.contains(".")) {
            return LocalDateTime.parse(text, TIME_FORMATTER_MS);
        }
        return LocalDateTime.parse(text, TIME_FORMATTER_SEC);
    }

    private static String guessLogLevel(String line) {
        String upperLine = line.toUpperCase();
        if (upperLine.contains("ERROR")) {
            return "ERROR";
        }
        if (upperLine.contains("WARN")) {
            return "WARN";
        }
        if (upperLine.contains("INFO")) {
            return "INFO";
        }
        return "UNKNOWN";
    }
}
