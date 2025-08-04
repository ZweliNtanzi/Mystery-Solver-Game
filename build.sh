#!/bin/bash

echo "Java Detective Game - Build Script"
echo "================================="

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo "Error: Java is not installed or not in PATH"
    echo "Please install Java 11 or higher"
    exit 1
fi

echo "Java found. Checking for SQLite JDBC driver..."

# Check if SQLite JDBC driver exists
if [ ! -f "lib/sqlite-jdbc-3.44.1.0.jar" ]; then
    echo "SQLite JDBC driver not found!"
    echo "Please run download_dependencies.sh first to download the required driver."
    exit 1
fi

echo "SQLite JDBC driver found. Compiling project..."

# Create bin directory if it doesn't exist
mkdir -p bin

# Compile all Java files with SQLite JDBC driver in classpath
javac -d bin -cp "src:lib/sqlite-jdbc-3.44.1.0.jar" src/gui/*.java src/game/*.java src/model/*.java src/data/*.java

if [ $? -ne 0 ]; then
    echo "Compilation failed!"
    exit 1
fi

echo "Compilation successful!"
echo ""
echo "To run the game, use: java -cp 'bin:lib/sqlite-jdbc-3.44.1.0.jar' gui.MainWindow"
echo ""
echo "Starting the game now..."
echo ""

# Run the game with SQLite JDBC driver in classpath
java -cp "bin:lib/sqlite-jdbc-3.44.1.0.jar" gui.MainWindow 