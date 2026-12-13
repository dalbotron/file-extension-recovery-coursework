# FileType

FileType определяет формат по содержимому. Команда восстановления сохраняет копию рядом с исходным файлом. Имена с точками сохраняются полностью, например `scan.03` → `scan.03.png`. Существующие файлы не заменяются.

## Запуск в Windows x64

[Релизы](https://github.com/dalbotron/file-extension-recovery-coursework/releases) · [Примеры](samples)

- **FileType.jar** включает JavaFX и Log4j. Установите Java 16 и выполните `java -jar FileType.jar`. Gradle и папка lib для запуска не нужны.
- **FileType-1.0.0.exe** — установщик со встроенной средой Java. Устанавливается для текущего пользователя. Цифровой подписи нет.
- **JavaDoc.zip** — справочник классов. Распакуйте и откройте index.html.

В окне укажите путь вручную или через «Обзор…». Нажмите «Определить тип» или «Сохранить копию». При запуске JAR в терминале JavaFX 16 может предупредить о загрузке из безымянного модуля. Это связано с упаковкой JavaFX в общий JAR. Графический режим проверен на Temurin 16.0.2.

## Примеры из консоли

Поместите папку samples рядом с FileType.jar и откройте PowerShell в этой папке сборки.

```powershell
java -jar FileType.jar samples/plan
java -jar FileType.jar --restore samples/plot
java -jar FileType.jar --restore samples/plot
```

Первая команда определит DOCX. Вторая создаст plot.png. Третья сообщит, что имя уже занято. Параметр --help выводит подсказку. Коды завершения — 0 при успехе, 1 при ошибке обработки и 2 при неверных аргументах. Для имени, начинающегося с двух дефисов, передайте полный путь.

Журнал Log4j пишется в stderr и logs/filetype.log. Для установленной версии папка logs находится в каталоге app приложения.

## Сборка

Для первой сборки нужны JDK 16, доступ к Gradle и Maven Central. Из корня проекта в PowerShell выполните

```powershell
.\gradlew.bat clean bundle
.\start.bat
```

Gradle 7.6.4 создаёт единый JAR, запускает 27 проверок JUnit и генерирует JavaDoc. Готовая сборка находится в build/release, документация — в build/release/docs/index.html, результаты тестов — в build/reports/tests/test/index.html. При импорте в IntelliJ IDEA используйте JDK 16 для Gradle JVM.

Для сборки установщика после clean bundle запустите `.\package-windows.ps1`. Требуются jpackage из JDK 16 и WiX 3.14 с candle.exe и light.exe в PATH. Результат появится в build/installer.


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
