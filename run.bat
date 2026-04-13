@echo off
SETLOCAL

:: Project path
set PROJECT_DIR=D:\projects\E_Learning_Management_System
cd /d %PROJECT_DIR%

:: JavaFX path
set JAVAFX_LIB="D:\Program Files\javafx-sdk-25.0.1\lib"

:: MySQL JDBC jar
set MYSQL_JAR=lib\mysql-connector-j-9.5.0.jar

:: Create bin folder if not exists
if not exist bin mkdir bin

:: Compile all Java files
echo Compiling Java files...
javac --module-path %JAVAFX_LIB% --add-modules javafx.controls,javafx.fxml -cp %MYSQL_JAR% -d bin src\view\*.java src\utils\*.java

IF ERRORLEVEL 1 (
    echo Compilation failed!
    pause
    exit /b 1
)

echo Compilation successful!

:: Run Login (Main class)
echo Running Application...
java --module-path %JAVAFX_LIB% --add-modules javafx.controls,javafx.fxml -cp "bin;%MYSQL_JAR%" view.Login

ENDLOCAL
pause
