@echo off
setlocal
cd /d "%~dp0"

call build.bat
if errorlevel 1 (
    echo.
    echo The application was not started because compilation failed.
    exit /b 1
)

echo.
echo Starting Campus Parking Management...
echo.
java -cp "%~dp0out" campusparking.Main
set "APP_EXIT_CODE=%ERRORLEVEL%"
exit /b %APP_EXIT_CODE%
