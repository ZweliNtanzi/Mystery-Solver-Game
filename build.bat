@echo off
echo Java Detective Game - Build Script
echo =================================

REM Check if Java is installed
java -version >nul 2>&1
if errorlevel 1 (
    echo Error: Java is not installed or not in PATH
    echo Please install Java 11 or higher
    pause
    exit /b 1
)

echo Java found. Checking for SQLite JDBC driver...

REM Check if SQLite JDBC driver exists
if not exist "lib/sqlite-jdbc-3.44.1.0.jar" (
    echo SQLite JDBC driver not found!
    echo Please run download_dependencies.bat first to download the required driver.
    pause
    exit /b 1
)

REM Check if SLF4J dependencies exist
if not exist "lib/slf4j-api-2.0.9.jar" (
    echo SLF4J API not found! Downloading...
    powershell -Command "& {Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/org/slf4j/slf4j-api/2.0.9/slf4j-api-2.0.9.jar' -OutFile 'lib/slf4j-api-2.0.9.jar'}"
)

if not exist "lib/slf4j-simple-2.0.9.jar" (
    echo SLF4J Simple not found! Downloading...
    powershell -Command "& {Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/org/slf4j/slf4j-simple/2.0.9/slf4j-simple-2.0.9.jar' -OutFile 'lib/slf4j-simple-2.0.9.jar'}"
)

echo SQLite JDBC driver and SLF4J dependencies found. Compiling project...

REM Create bin directory if it doesn't exist
if not exist "bin" mkdir bin

REM Compile all Java files with SQLite JDBC driver and SLF4J dependencies in classpath
javac -d bin -cp "src;lib/sqlite-jdbc-3.44.1.0.jar;lib/slf4j-api-2.0.9.jar;lib/slf4j-simple-2.0.9.jar" src/gui/*.java src/game/*.java src/model/*.java src/data/*.java

if errorlevel 1 (
    echo Compilation failed!
    pause
    exit /b 1
)

echo Compilation successful!
echo.
echo To run the game, use: java -cp "bin;lib/sqlite-jdbc-3.44.1.0.jar;lib/slf4j-api-2.0.9.jar;lib/slf4j-simple-2.0.9.jar" gui.MainWindow
echo.
echo Starting the game now...
echo.

REM Run the game with SQLite JDBC driver and SLF4J dependencies in classpath
java -cp "bin;lib/sqlite-jdbc-3.44.1.0.jar;lib/slf4j-api-2.0.9.jar;lib/slf4j-simple-2.0.9.jar" gui.MainWindow

pause 