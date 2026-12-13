package filetype;

import java.io.IOException;
import java.nio.file.*;
import org.apache.logging.log4j.*;

/** Общие операции графического и консольного режимов. */
final class Recovery {
    /** Журнал операций. */
    private static final Logger LOG = LogManager.getLogger(Recovery.class);
    /** Анализатор содержимого. */
    private final Detector detector;

    /** Создаёт сервис с заданным анализатором.
     * @param detector источник сведений о формате
     */
    Recovery(Detector detector) {
        this.detector = detector;
    }

    /** Определяет тип и при явном запросе сохраняет копию.
     * @param source путь к выбранному файлу
     * @param restore разрешение на копирование
     * @return сообщение для пользователя
     * @throws IOException при ошибке анализа или копирования
     */
    String process(Path source, boolean restore) throws IOException {
        try {
            String type = detector.detect(source);
            String result = restore ? copy(source, type) : "Определён формат ." + type;
            LOG.info("{} — {}", source.getFileName(), result);
            return result;
        } catch (IOException ex) {
            LOG.warn("{} — {}", source.getFileName(), ex.getMessage());
            throw ex;
        }
    }

    /** Добавляет расширение к полному имени, сохраняя исходник.
     * @param source оригинал
     * @param type распознанное расширение
     * @return итог операции
     * @throws IOException если копия не создана
     */
    private String copy(Path source, String type) throws IOException {
        String name = source.getFileName().toString();
        if (name.toLowerCase(java.util.Locale.ROOT).endsWith("." + type))
            return "Расширение ." + type + " уже указано.";
        Path target = source.resolveSibling(name + "." + type);
        try {
            Files.copy(source, target);
            return "Создана копия " + target.getFileName();
        } catch (FileAlreadyExistsException ex) {
            throw new IOException("Имя " + target.getFileName() + " уже занято.", ex);
        }
    }
}
