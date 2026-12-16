@echo off
setlocal
cd /d "%~dp0"
call run.bat
set "APP_EXIT_CODE=%ERRORLEVEL%"
echo.
pause
exit /b %APP_EXIT_CODE%
