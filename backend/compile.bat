@echo off
echo Compiling Scribble.io Patterns Project...
if not exist out mkdir out
dir /s /b src\main\java\*.java > sources.txt
javac -d out @sources.txt
if %ERRORLEVEL% == 0 (
    echo.
    echo ✓ Compilation successful!
    echo Run with:  java -cp out com.scribble.server.ScribbleServer
) else (
    echo.
    echo ✗ Compilation failed. Check errors above.
)
