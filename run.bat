@echo off
setlocal
cd /d "%~dp0"
if not exist bin mkdir bin
dir /s /b "src\*.java" > sources.tmp
javac -cp "lib\mysql-connector-j-8.4.0.jar" -d bin @sources.tmp
if errorlevel 1 (
    echo Kompilasi gagal. Periksa pesan error di atas.
    del sources.tmp
    pause
    exit /b 1
)
del sources.tmp
java -cp "bin;lib\mysql-connector-j-8.4.0.jar" bloomspace.Main
endlocal
