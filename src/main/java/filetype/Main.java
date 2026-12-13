package filetype;

import java.io.IOException;
import java.nio.file.Path;
import javafx.application.Application;

/** Точка входа в FileType. */
public final class Main {
    /** Исключает создание экземпляров. */
    private Main() {}

    /** Выбирает режим запуска.
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        if (args.length == 0) {
            Application.launch(Window.class);
        } else {
            System.exit(runConsole(args));
        }
    }

    /** @param args параметры консольного запуска
     * @return 0 при успехе, 1 при ошибке файла, 2 при ошибке аргументов
     */
    static int runConsole(String[] args) {
        if (args.length == 1 && args[0].equals("--help")) return usage(0);
        if (!validArguments(args)) return usage(2);
        try {
            var service = new Recovery(new Detector());
            Path source = Path.of(args[args.length - 1]);
            System.out.println(service.process(source, args.length == 2));
            return 0;
        } catch (IOException | RuntimeException ex) {
            System.err.println("Ошибка: " + ex.getMessage());
            return 1;
        }
    }

    /** @param args параметры запуска
     * @return указан ли путь с допустимой командой
     */
    private static boolean validArguments(String[] args) {
        if (args.length == 1) return !args[0].startsWith("--");
        return args.length == 2 && args[0].equals("--restore")
                && !args[1].startsWith("--");
    }

    /** @param code код завершения
     * @return переданный код после печати подсказки
     */
    private static int usage(int code) {
        System.out.println("java -jar FileType.jar [--restore] <file>");
        return code;
    }
}
