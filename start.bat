@echo off
cd /d "%~dp0"
chcp 65001 >nul
java -Dfile.encoding=UTF-8 --module-path lib --add-modules javafx.controls -jar FileType.jar %*
if errorlevel 1 pause
