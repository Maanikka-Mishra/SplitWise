@echo off
echo Starting SplitWise with Backend...
echo.

REM Check if Node.js is installed
node --version >nul 2>&1
if %errorlevel% neq 0 (
    echo Error: Node.js is not installed
    echo Please install Node.js from https://nodejs.org/
    pause
    exit /b 1
)

REM Check if package.json exists
if not exist "package.json" (
    echo Error: package.json not found
    pause
    exit /b 1
)

echo Installing dependencies...
call npm install

if %errorlevel% neq 0 (
    echo Error: Failed to install dependencies
    pause
    exit /b 1
)

echo Starting backend server...
echo.
echo The SplitWise application will be available at:
echo - Backend API: http://localhost:3000/api
echo - Frontend: http://localhost:3000
echo.
echo Press Ctrl+C to stop the server
echo.

start http://localhost:3000
call npm start
