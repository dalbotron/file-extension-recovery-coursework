package filetype;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/** Определяет формат по заголовку и структуре ZIP. */
final class Detector {
    /** Список правил в порядке проверки. */
    private final List<Signature> rules;
    /** Число байтов для первичного анализа. */
    private final int limit;

    /** Загружает правила один раз при создании анализатора.
     * @throws IOException если ресурс недоступен
     */
    Detector() throws IOException {
        var stream = getClass().getResourceAsStream("/signatures.txt");
        if (stream == null) throw new IOException("Нет базы сигнатур.");
        try (var reader = new BufferedReader(new InputStreamReader(stream,
                java.nio.charset.StandardCharsets.UTF_8))) {
            rules = reader.lines().map(String::strip)
                    .filter(s -> !s.isEmpty() && !s.startsWith("#"))
                    .map(Signature::parse).toList();
        }
        limit = rules.stream().mapToInt(Signature::end).max().orElseThrow();
    }

    /** Анализирует обычный файл без перехода по ссылке.
     * @param path исходный путь
     * @return расширение без точки
     * @throws IOException при ошибке чтения или неизвестном формате
     */
    String detect(Path path) throws IOException {
        if (!Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS))
            throw new IOException("Укажите доступный обычный файл.");
        byte[] data;
        try (var input = Files.newInputStream(path)) {
            data = input.readNBytes(limit);
        }
        if (data.length == 0) throw new IOException("Файл пуст.");
        var rule = rules.stream().filter(r -> r.matches(data)).findFirst()
                .orElseThrow(() -> new IOException("Сигнатура не найдена."));
        return rule.extension().equals("zip") ? inspectZip(path) : rule.extension();
    }

    /** Уточняет тип контейнера по именам его записей.
     * @param path путь к архиву
     * @return тип документа либо zip
     * @throws IOException при ошибке открытия архива
     */
    private String inspectZip(Path path) throws IOException {
        try (var zip = new ZipFile(path.toFile())) {
            if (zip.getEntry("[Content_Types].xml") != null) {
                if (zip.getEntry("word/document.xml") != null) return "docx";
                if (zip.getEntry("xl/workbook.xml") != null) return "xlsx";
                if (zip.getEntry("ppt/presentation.xml") != null) return "pptx";
            }
            return "zip";
        } catch (ZipException ex) {
            throw new IOException("Не удалось прочитать структуру ZIP.", ex);
        }
    }
}
