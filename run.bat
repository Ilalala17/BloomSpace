
@echo off
setlocal
cd /d "%~dp0"

if not exist bin mkdir bin

echo Mengompilasi seluruh file Java...

powershell -NoProfile -ExecutionPolicy Bypass -Command "$files = Get-ChildItem -Path 'src' -Recurse -Filter '*.java' | ForEach-Object { $_.FullName }; if ($files.Count -eq 0) { exit 1 }; & javac -encoding UTF-8 -cp 'lib\mysql-connector-j-8.4.0.jar' -d bin $files; exit $LASTEXITCODE"

if errorlevel 1 (
    echo.
    echo Kompilasi gagal. Periksa pesan error di atas.
    pause
    exit /b 1
)

echo.
echo Kompilasi berhasil!
echo Menjalankan BloomSpace...

java -cp "bin;lib\mysql-connector-j-8.4.0.jar" bloomspace.Main

pause
endlocal
