@echo off
echo Downloading SQLite JDBC Driver...
echo =================================

REM Create lib directory if it doesn't exist
if not exist "lib" mkdir lib

REM Download SQLite JDBC driver
echo Downloading sqlite-jdbc-3.44.1.0.jar...
powershell -Command "& {Invoke-WebRequest -Uri 'https://github.com/xerial/sqlite-jdbc/releases/download/3.44.1.0/sqlite-jdbc-3.44.1.0.jar' -OutFile 'lib/sqlite-jdbc-3.44.1.0.jar'}"

REM Download SLF4J API
echo Downloading slf4j-api-2.0.9.jar...
powershell -Command "& {Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/org/slf4j/slf4j-api/2.0.9/slf4j-api-2.0.9.jar' -OutFile 'lib/slf4j-api-2.0.9.jar'}"

REM Download SLF4J Simple
echo Downloading slf4j-simple-2.0.9.jar...
powershell -Command "& {Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/org/slf4j/slf4j-simple/2.0.9/slf4j-simple-2.0.9.jar' -OutFile 'lib/slf4j-simple-2.0.9.jar'}"

if exist "lib/sqlite-jdbc-3.44.1.0.jar" (
    echo SQLite JDBC driver downloaded successfully!
) else (
    echo Failed to download SQLite JDBC driver.
    echo Please download it manually from: https://github.com/xerial/sqlite-jdbc/releases
    echo and place it in the lib/ directory.
)

if exist "lib/slf4j-api-2.0.9.jar" (
    echo SLF4J API downloaded successfully!
) else (
    echo Failed to download SLF4J API.
)

if exist "lib/slf4j-simple-2.0.9.jar" (
    echo SLF4J Simple downloaded successfully!
) else (
    echo Failed to download SLF4J Simple.
)

echo.
echo You can now run the game using build.bat

pause 