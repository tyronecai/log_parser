package cn.yottabyte.logparser;

import static cn.yottabyte.logparser.LogLexer.YYEOF;

import java.io.*;
import java.nio.file.Files;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class LogParser {
  // https://youtu.be/LgGNxPl6c9k?t=701
 // Netflix Jflex
  public static void test1(String filename) throws Exception {
    long start = System.currentTimeMillis();

    try (Reader reader = new BufferedReader(new FileReader(filename))) {
      LogLexer lexer = new LogLexer(reader);
      while (lexer.yylex() != YYEOF) {
        // 解析器会自动输出 JSON
      }
    }
    System.out.println("test1 耗时(ms): " + (System.currentTimeMillis() - start));
  }

  static final Pattern LOG_PATTERN =
      Pattern.compile(
          "^(\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2})\\s+(INFO|ERROR|WARN|DEBUG|TRACE)\\s+\\[([A-Za-z0-9_-]+)\\]\\s+(.*)$");

  static final com.google.re2j.Pattern RE2J_LOG_PATTERN =
      com.google.re2j.Pattern.compile(
          "^(\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2})\\s+(INFO|ERROR|WARN|DEBUG|TRACE)\\s+\\[([A-Za-z0-9_-]+)\\]\\s+(.*)$");

  public static void test2(String filename) throws Exception {
    long start = System.currentTimeMillis();
    try (Stream<String> lines = Files.lines(new File(filename).toPath())) {
      lines.forEach(
          line -> {
            Matcher m = LOG_PATTERN.matcher(line);
            if (m.matches()) {
              String.format(
                  "{\"time\":\"%s\",\"level\":\"%s\",\"module\":\"%s\",\"message\":\"%s\"}%n",
                  m.group(1), m.group(2), m.group(3), m.group(4));
            }
          });
    }
    System.out.println("test2 耗时(ms): " + (System.currentTimeMillis() - start));
  }

  public static void test3(String filename) throws Exception {
    long start = System.currentTimeMillis();
    try (Stream<String> lines = Files.lines(new File(filename).toPath())) {
      lines.forEach(
          line -> {
            com.google.re2j.Matcher m = RE2J_LOG_PATTERN.matcher(line);
            if (m.matches()) {
              String.format(
                  "{\"time\":\"%s\",\"level\":\"%s\",\"module\":\"%s\",\"message\":\"%s\"}%n",
                  m.group(1), m.group(2), m.group(3), m.group(4));
            }
          });
    }
    System.out.println("test3 耗时(ms): " + (System.currentTimeMillis() - start));
  }

  public static void main(String[] args) throws Exception {
    String filename = "sample.log";
    for (int i = 0; i < 100; i++) {
      test1(filename);
      test2(filename);
      test3(filename);
    }
  }
}
