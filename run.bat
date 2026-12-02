@echo off
setlocal enabledelayedexpansion

if not exist out mkdir out

echo Compiling Java source files...
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt
set COMPILE_STATUS=%ERRORLEVEL%
del sources.txt

if not %COMPILE_STATUS%==0 (
    echo.
    echo [ERROR] Compilation failed! Please check the errors above.
    exit /b %COMPILE_STATUS%
)

echo Compilation successful. Launching Supermarket Management System...
java -cp out com.supermarket.Main
