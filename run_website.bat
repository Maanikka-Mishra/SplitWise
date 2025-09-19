@echo off
echo Starting SplitWise Website...
echo.

REM Check if we have the required files
if not exist "index.html" (
    echo Error: index.html not found
    pause
    exit /b 1
)

if not exist "styles.css" (
    echo Error: styles.css not found
    pause
    exit /b 1
)

if not exist "script.js" (
    echo Error: script.js not found
    pause
    exit /b 1
)

echo Opening SplitWise website in your default browser...
echo.
echo The website will open in your browser.
echo You can also manually open index.html in any web browser.
echo.

REM Try to open in default browser
start index.html

echo Website should now be open in your browser!
echo.
echo Features available:
echo - Dashboard with expense overview
echo - Add and manage expenses
echo - Add and manage users
echo - Add and manage groups
echo - Analytics and insights
echo - All data is stored in browser memory (not saved)
echo.
pause

