@echo off
title Electronic Book Management
if not exist out mkdir out

echo Compiling Electronic Book Management...
javac -cp "lib/*" -d out src\*.java

if errorlevel 1 (
    echo.
    echo Compilation failed. Please check the error messages above.
    pause
    exit /b 1
)

echo.
echo Starting Electronic Book Management...
java -cp "out;lib/*" Main

pause
