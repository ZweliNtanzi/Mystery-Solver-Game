@echo off
echo Java Detective Game - Simple Build Script
echo ========================================

REM Check if Java is installed
java -version >nul 2>&1
if errorlevel 1 (
    echo Error: Java is not installed or not in PATH
    echo Please install Java 11 or higher
    pause
    exit /b 1
)

echo Java found. Compiling project...

REM Create bin directory if it doesn't exist
if not exist "bin" mkdir bin

REM Compile all Java files without SQLite dependency
javac -d bin -cp "src" src/gui/*.java src/game/*.java src/model/*.java src/data/*.java

if errorlevel 1 (
    echo Compilation failed!
    pause
    exit /b 1
)

echo Compilation successful!
echo.
echo To run the game, use: java -cp bin gui.MainWindow
echo.
echo Starting the game now...
echo.

REM Run the game
java -cp bin gui.MainWindow

pause 