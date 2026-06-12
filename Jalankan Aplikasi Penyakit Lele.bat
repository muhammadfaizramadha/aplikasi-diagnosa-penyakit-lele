@echo off
setlocal EnableDelayedExpansion
title Aplikasi Penyakit Lele

cd /d "%~dp0"

echo ============================================
echo   Aplikasi Penyakit Lele
echo ============================================
echo.
echo Menyiapkan aplikasi...

where java >nul 2>nul
if errorlevel 1 (
    echo.
    echo Java belum terpasang atau belum masuk PATH.
    echo Silakan install JDK terlebih dahulu, lalu jalankan file ini lagi.
    echo.
    pause
    exit /b 1
)

where javac >nul 2>nul
if errorlevel 1 (
    echo.
    echo Java Compiler ^(javac^) belum tersedia.
    echo Pastikan yang terpasang adalah JDK, bukan hanya JRE.
    echo.
    pause
    exit /b 1
)

if not exist "target\classes" (
    mkdir "target\classes"
)

set "SOURCE_LIST=%TEMP%\aplikasi-penyakit-lele-sources.txt"
if exist "%SOURCE_LIST%" del "%SOURCE_LIST%"

for /R "src\main\java" %%F in (*.java) do (
    set "JAVA_FILE=%%F"
    set "JAVA_FILE=!JAVA_FILE:\=/!"
    echo "!JAVA_FILE!" >> "%SOURCE_LIST%"
)

echo Meng-compile program...
javac -encoding UTF-8 -d "target\classes" @"%SOURCE_LIST%"
if errorlevel 1 (
    echo.
    echo Compile gagal. Periksa pesan error di atas.
    echo.
    pause
    exit /b 1
)

if /I "%~1"=="--compile-only" (
    echo Compile berhasil.
    exit /b 0
)

echo.
echo Membuka aplikasi...
echo.
java -cp "target\classes" com.leleapp.Main

if errorlevel 1 (
    echo.
    echo Aplikasi berhenti karena error.
    echo.
    pause
    exit /b 1
)

endlocal
