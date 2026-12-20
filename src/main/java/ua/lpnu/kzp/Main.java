package ua.lpnu.kzp;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/** Точка входу консольного застосунку каталогу фільмів (Варіант 8). */
public final class Main {
    private Main() {
    }

    /**
     * Запускає обробку CLI-аргументів, читання CSV, обчислення та вивід звіту.
     *
     * @param args аргументи командного рядка
     */
    public static void main(String[] args) {
        if (args.length == 1 && "--version".equals(args[0])) {
            System.out.printf("%s%n", BuildInfo.version());
            return;
        }
        if (args.length > 0 && "--help".equals(args[0])) {
            System.out.printf(
                    "Використання: java -jar lab01-1.0.0.jar [--help] [--version] [--input <файл>] [--output <файл>]%n");
            return;
        }

        Path inputPath = Path.of("data", "input.csv");
        Path outputPath = Path.of("out", "report.txt");

        for (int i = 0; i < args.length; i++) {
            if ("--input".equals(args[i]) && i + 1 < args.length) {
                inputPath = Path.of(args[++i]);
            } else if ("--output".equals(args[i]) && i + 1 < args.length) {
                outputPath = Path.of(args[++i]);
            }
        }

        try {
            List<String> lines = FileReport.readLines(inputPath);
            MovieParser.ParseResult parsed = MovieParser.parse(lines);
            MovieMetrics.Summary summary = MovieMetrics.calculate(parsed.movies());
            String report = ReportFormatter.format(summary, parsed.errors());

            System.out.print(report);
            FileReport.writeReport(outputPath, report);
        } catch (IOException exception) {
            System.err.printf("Помилка роботи з файлом: %s%n", exception.getMessage());
            System.exit(1);
        }
    }
}