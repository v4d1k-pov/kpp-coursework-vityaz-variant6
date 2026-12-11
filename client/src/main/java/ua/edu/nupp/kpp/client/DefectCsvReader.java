package ua.edu.nupp.kpp.client;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Початок CSV-імпорту (етап III): послідовне читання файлу без фонового потоку.
 * Формат: location_id;defect_type;traffic;capacity;severity_score;accident_score
 */
public final class DefectCsvReader {
    private static final int COLUMNS = 6;

    private DefectCsvReader() {
    }

    /** Пропускає заголовок і повертає перший коректний рядок як клієнтський Defect. */
    public static Defect readFirstDefect(Path path) throws IOException {
        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) {
                continue;
            }
            Defect defect = parse(line);
            if (defect != null) {
                return defect;
            }
        }
        throw new IllegalArgumentException("У файлі " + path + " немає коректних рядків даних");
    }

    /** Повертає null, якщо рядок не відповідає формату (кількість полів не 6). */
    static Defect parse(String line) {
        String[] parts = line.split(";", -1);
        if (parts.length != COLUMNS) {
            return null;
        }
        try {
            Defect d = new Defect();
            d.setLocationId(Long.parseLong(parts[0].trim()));
            d.setDefectType(parts[1].trim());
            d.setTrafficPerDay(Double.parseDouble(parts[2].trim()));
            d.setCapacityPerDay(Double.parseDouble(parts[3].trim()));
            d.setSeverityScore(Double.parseDouble(parts[4].trim()));
            d.setAccidentScore(Double.parseDouble(parts[5].trim()));
            return d;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Некоректне число у рядку CSV: " + line);
        }
    }
}
