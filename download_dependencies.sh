#!/bin/bash

echo "Downloading SQLite JDBC Driver..."
echo "================================="

# Create lib directory if it doesn't exist
mkdir -p lib

# Download SQLite JDBC driver
echo "Downloading sqlite-jdbc-3.44.1.0.jar..."
if command -v curl &> /dev/null; then
    curl -L -o lib/sqlite-jdbc-3.44.1.0.jar https://github.com/xerial/sqlite-jdbc/releases/download/3.44.1.0/sqlite-jdbc-3.44.1.0.jar
elif command -v wget &> /dev/null; then
    wget -O lib/sqlite-jdbc-3.44.1.0.jar https://github.com/xerial/sqlite-jdbc/releases/download/3.44.1.0/sqlite-jdbc-3.44.1.0.jar
else
    echo "Error: Neither curl nor wget found. Please install one of them or download manually."
    exit 1
fi

if [ -f "lib/sqlite-jdbc-3.44.1.0.jar" ]; then
    echo "SQLite JDBC driver downloaded successfully!"
    echo ""
    echo "You can now run the game using build.sh"
else
    echo "Failed to download SQLite JDBC driver."
    echo "Please download it manually from: https://github.com/xerial/sqlite-jdbc/releases"
    echo "and place it in the lib/ directory."
fi 