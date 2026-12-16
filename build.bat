@echo off
setlocal
cd /d "%~dp0"

if not exist out mkdir out

rem Produce a javac argument file containing every source in the five packages.
(
    echo src/main/java/campusparking/Main.java
    for %%D in (mvc parking driver reservation observer) do (
        for %%F in ("src\main\java\campusparking\%%D\*.java") do (
            echo src/main/java/campusparking/%%D/%%~nxF
        )
    )
) > out\sources.args

echo Compiling all Campus Parking Java source files...
javac --release 17 -encoding UTF-8 -d out @out/sources.args
if errorlevel 1 (
    echo.
    echo BUILD FAILED. Review the compiler errors above.
    exit /b 1
)

echo BUILD SUCCESSFUL.
exit /b 0
