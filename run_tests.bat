@echo off
REM run_tests.bat - Windows test runner.
setlocal enabledelayedexpansion
set ROOT=%~dp0
set PASS=0
set FAIL=0

for %%F in ("%ROOT%tests\test*.json") do (
    set INPUT=%%F
    set NAME=%%~nF
    set EXPECTED=%ROOT%tests\!NAME!.expected.xml

    if exist "!EXPECTED!" (
        call "%ROOT%json2xml.bat" < "!INPUT!" > "%TEMP%\__j2x_actual.xml" 2>nul

        fc /W "!EXPECTED!" "%TEMP%\__j2x_actual.xml" >nul 2>&1
        if errorlevel 1 (
            echo FAIL  !NAME!
            echo ----- expected -----
            type "!EXPECTED!"
            echo ----- actual -------
            type "%TEMP%\__j2x_actual.xml"
            echo --------------------
            set /a FAIL+=1
        ) else (
            echo PASS  !NAME!
            set /a PASS+=1
        )
    )
)

del "%TEMP%\__j2x_actual.xml" 2>nul
echo.
echo Results: %PASS% passed, %FAIL% failed
if %FAIL% gtr 0 exit /b 1
exit /b 0
