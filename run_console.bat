@echo off
echo Starting SplitWise Console Application...
echo.

REM Check if Java is installed
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo Error: Java is not installed or not in PATH
    echo Please install Java 11 or later
    pause
    exit /b 1
)

echo Compiling application...
javac -cp "src/main/java" -d "build" src/main/java/com/splitwise/ConsoleSplitWiseApplication.java

if %errorlevel% neq 0 (
    echo Error: Compilation failed
    pause
    exit /b 1
)

echo Starting application...
java -cp "build" com.splitwise.ConsoleSplitWiseApplication

pause

