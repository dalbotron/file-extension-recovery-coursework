package filetype;

import java.io.IOException;
import java.nio.file.Path;
import javafx.application.Application;

/** Точка входа в FileType. */
public final class Main {
    /** Исключает создание экземпляров. */
    private Main() {}

    /** Выбирает режим запуска.
     * @param args путь, команда восстановления с путём или пустой массив
     */
    public static void main(String[] args) {
        if (args.length == 0) {
            Application.launch(Window.class);
            return;
        }
        boolean restore = args.length == 2 && args[0].equals("--restore");
        if ((!restore && args.length != 1) || args[0].equals("--help")
                || (args.length == 1 && args[0].equals("--restore"))) {
            System.out.println("java -jar FileType.jar [--restore] <file>");
            if (!args[0].equals("--help")) System.exit(2);
            return;
        }
        try {
            var service = new Recovery(new Detector());
            System.out.println(service.process(Path.of(args[args.length - 1]), restore));
        } catch (IOException | RuntimeException ex) {
            System.err.println("Ошибка: " + ex.getMessage());
            System.exit(1);
        }
    }
}
