@echo off
cd /d "%~dp0"
chcp 65001 >nul
if exist FileType.jar (
    java -Dfile.encoding=UTF-8 -jar FileType.jar %*
) else if exist build\libs\FileType.jar (
    java -Dfile.encoding=UTF-8 -jar build\libs\FileType.jar %*
) else (
    echo Run gradlew.bat bundle first.
    pause
    exit /b 2
)
if errorlevel 1 pause
