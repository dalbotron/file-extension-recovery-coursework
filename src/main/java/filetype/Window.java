package filetype;

import java.io.*;
import java.nio.file.Path;
import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.*;

/** Окно для анализа и восстановления одного файла. */
public final class Window extends Application {
    /** Путь к файлу. */
    private final TextField path = new TextField();
    /** Результат операции. */
    private final Label status = new Label("Выберите файл для проверки.");
    /** Панель кнопок. */
    private final HBox actions = new HBox(12);
    /** Общий сервис приложения. */
    private Recovery service;

    /** Конструктор для JavaFX. */
    public Window() {}

    /** Собирает элементы управления и показывает окно.
     * @param stage основная сцена приложения
     */
    @Override public void start(Stage stage) {
        var title = new Label("Восстановление расширения");
        title.setStyle("-fx-font-size: 23; -fx-font-weight: bold;");
        var browse = new Button("Обзор…");
        browse.setOnAction(e -> choose(stage));
        path.setPromptText("Путь к файлу");
        HBox.setHgrow(path, Priority.ALWAYS);
        var check = new Button("Определить тип");
        var save = new Button("Сохранить копию");
        check.setOnAction(e -> run(false));
        save.setOnAction(e -> run(true));
        actions.getChildren().addAll(check, save);
        status.setWrapText(true);
        var root = new VBox(16, title, new HBox(10, path, browse), actions,
                status, new Label("Копия сохраняется рядом с оригиналом."));
        root.setPadding(new Insets(24));
        root.setStyle("-fx-font: 15 'Segoe UI'; -fx-background-color: #f3f6fb;");
        check.setStyle("-fx-base: #125c86; -fx-text-fill: white;");
        stage.setScene(new Scene(root, 590, 270));
        stage.setTitle("FileType");
        stage.setMinWidth(520);
        stage.setMinHeight(315);
        stage.show();
        try {
            service = new Recovery(new Detector());
        } catch (IOException | RuntimeException error) {
            finish(error.getMessage(), true);
            actions.setDisable(true);
        }
    }

    /** Переносит выбранный путь в поле ввода.
     * @param stage родительское окно
     */
    private void choose(Stage stage) {
        File file = new FileChooser().showOpenDialog(stage);
        if (file != null) path.setText(file.getAbsolutePath());
    }

    /** Запускает файловую операцию в фоновом потоке.
     * @param restore нужно ли записать копию
     */
    private void run(boolean restore) {
        String input = path.getText();
        Task<String> job = new Task<>() {
            /** @return сообщение об операции
             * @throws IOException при недоступности файла
             */
            @Override protected String call() throws IOException {
                return service.process(Path.of(input), restore);
            }
        };
        actions.getParent().setDisable(true);
        status.setText("Выполняется проверка…");
        job.setOnSucceeded(e -> finish(job.getValue(), false));
        job.setOnFailed(e -> finish(job.getException().getMessage(), true));
        new Thread(job, "file-operation").start();
    }

    /** Показывает результат и возвращает доступ к кнопкам.
     * @param text сообщение
     * @param error признак ошибки
     */
    private void finish(String text, boolean error) {
        actions.getParent().setDisable(false);
        status.setStyle("-fx-font-weight: bold; -fx-text-fill: "
                + (error ? "#a13329" : "#126550") + ";");
        status.setText(text);
    }
}
