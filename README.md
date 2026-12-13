# FileType

Программа определяет формат по содержимому. По запросу она создаёт рядом с исходным файлом копию с подходящим расширением. Существующие файлы не заменяются. Имена с точками сохраняются полностью, например `scan.03` → `scan.03.png`.

## Материалы курсовой работы

- [Скачать готовую программу с JavaDoc и примерами](dist/FileType-Java16.zip?raw=true). Распакуйте архив и откройте start.bat внутри папки FileType.

## Сборка

Windows x64, JDK 16 (проверено на Temurin 16.0.2). При первой сборке нужен доступ к Gradle и Maven Central. Из корня проекта в PowerShell выполните

```powershell
java -version
.\gradlew.bat clean bundle
```

Сборка Gradle 7.6.4 запускает тесты JUnit, формирует JavaDoc и каталог `build/release`. Результаты тестов находятся в `build/reports/tests/test/index.html`. Документация доступна в `build/release/docs/index.html`. Для запуска отдельно от проекта скопируйте весь каталог release вместе с lib. При импорте в IntelliJ IDEA откройте build.gradle и выберите JDK 16 для Gradle JVM.

## Запуск

В готовой поставке откройте `start.bat`. Сценарий подключает модули JavaFX 16. В окне укажите путь вручную или через «Обзор…». Нажмите «Определить тип» или «Сохранить копию».

Для терминала из папки с JAR и примерами

```powershell
java -jar FileType.jar samples/plan
java -jar FileType.jar --restore samples/plot
java -jar FileType.jar --restore samples/plot
```

Ожидаются docx, создание plot.png и отказ от повторной записи. Для проверки хеша используйте `Get-FileHash samples/plot, samples/plot.png`. Если кириллица в терминале искажена, выполните `chcp 65001` и добавьте аргумент `-Dfile.encoding=UTF-8` перед `-jar` в двойных кавычках. При запуске через start.bat кодировка настроена автоматически.

Коды выхода CLI — 0 при успехе, 1 при ошибке обработки, 2 при неверных аргументах. Журнал Log4j пишется в stderr и logs/filetype.log относительно рабочего каталога. Для работы используйте доступную для записи папку.

## Поддерживаемые расширения

- Изображения — png, jpg, gif, bmp, tif, webp.
- Документы — pdf, rtf, docx, xlsx, pptx.
- Архивы — zip, gz, 7z, rar, xz, bz2, tar.
- Звук и видео — wav, avi, flac, ogg, mid.
- Базы данных — sqlite.

26 правил находятся в src/main/resources/signatures.txt. Три дополнительных варианта определяются по именам записей ZIP. Для изменения базы укажите расширение, десятичное смещение и шестнадцатеричные пары. Пара ?? означает один произвольный байт. Сначала размещайте более частные правила. Пересоберите проект.

## Ограничения

Программа не восстанавливает повреждённое содержимое и не проверяет безопасность файла. Для JPEG используется вариант jpg. В случае неподдерживаемого ZIP-пакета, например JAR, результатом может быть zip. Форматы с макросами и шаблоны Office отдельно не различаются. Для неизвестной сигнатуры копия не создаётся.

## Источники

- [G. Kessler, File Signatures](https://www.garykessler.net/library/file_sigs_GCK_latest.html)
- [W3C, PNG](https://www.w3.org/TR/png-3/)
- [PKWARE, APPNOTE](https://pkware.cachefly.net/webdocs/casestudies/APPNOTE.TXT)
- [Library of Congress, DOCX](https://www.loc.gov/preservation/digital/formats/fdd/fdd000397.shtml)
- [RFC 1952, GZIP](https://www.rfc-editor.org/rfc/rfc1952)
