@echo off
if not exist "lib" mkdir "lib"

set JAR_NAME=sqlite-jdbc-3.41.2.1.jar
set JAR_URL=https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.41.2.1/%JAR_NAME%
set SLF4J_NAME=slf4j-api-1.7.36.jar
set SLF4J_URL=https://repo1.maven.org/maven2/org/slf4j/slf4j-api/1.7.36/%SLF4J_NAME%
set SLF4J_SIMPLE=slf4j-simple-1.7.36.jar
set SLF4J_SIMPLE_URL=https://repo1.maven.org/maven2/org/slf4j/slf4j-simple/1.7.36/%SLF4J_SIMPLE%

if not exist lib\%JAR_NAME% (
    echo Downloading SQLite JDBC Connector...
    powershell -Command "Invoke-WebRequest -Uri '%JAR_URL%' -OutFile 'lib\%JAR_NAME%'"
)
if not exist lib\%SLF4J_NAME% (
    powershell -Command "Invoke-WebRequest -Uri '%SLF4J_URL%' -OutFile 'lib\%SLF4J_NAME%'"
)
if not exist lib\%SLF4J_SIMPLE% (
    powershell -Command "Invoke-WebRequest -Uri '%SLF4J_SIMPLE_URL%' -OutFile 'lib\%SLF4J_SIMPLE%'"
)

echo Compiling ShoppingCartGUI.java...
javac -cp ".;lib\sqlite-jdbc-3.41.2.1.jar;lib\slf4j-api-1.7.36.jar;lib\slf4j-simple-1.7.36.jar" ShoppingCartGUI.java

if %ERRORLEVEL% equ 0 (
    echo Running application...
    java -cp ".;lib\sqlite-jdbc-3.41.2.1.jar;lib\slf4j-api-1.7.36.jar;lib\slf4j-simple-1.7.36.jar" ShoppingCartGUI
) else (
    echo Compilation failed.
    pause
)
