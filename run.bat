@echo off
setlocal enabledelayedexpansion

if not exist out mkdir out
if exist sources.txt del sources.txt

echo Compiling Java source files...
for /r src %%f in (*.java) do (
    set "filepath=%%f"
    set "filepath=!filepath:\=/!"
    echo "!filepath!" >> sources.txt
)

javac -d out @sources.txt
set COMPILE_STATUS=%ERRORLEVEL%
if exist sources.txt del sources.txt

if not %COMPILE_STATUS%==0 (
    echo.
    echo [ERROR] Compilation failed! Please check the errors above.
    exit /b %COMPILE_STATUS%
)

echo Compilation successful. Launching Supermarket Management System...
java -cp out com.supermarket.Main
