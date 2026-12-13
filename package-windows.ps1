# Run from the project root after gradlew.bat clean bundle (JDK 16, WiX 3.x).
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
if (!(Test-Path 'build/libs/FileType.jar')) { throw 'Run gradlew.bat clean bundle first.' }
Get-Command jpackage,candle,light | Out-Null
jpackage --type app-image --input build/libs --main-jar FileType.jar --name FileType --app-version 1.0.0 --dest build/windows --add-modules java.base,java.desktop,java.logging,java.naming,java.management,java.sql,java.xml,jdk.unsupported,jdk.charsets,jdk.crypto.ec,java.scripting,java.instrument,java.security.jgss --java-options '-Dfiletype.logs=$APPDIR/logs'
if ($LASTEXITCODE -ne 0) { throw 'App image failed.' }
jpackage --type exe --app-image build/windows/FileType --name FileType --app-version 1.0.0 --dest build/installer --win-per-user-install --win-menu --win-shortcut --win-dir-chooser --win-upgrade-uuid 'ab019e6b-1e1a-471d-8a3c-f2cc14a93469'
if ($LASTEXITCODE -ne 0) { throw 'Installer failed.' }
