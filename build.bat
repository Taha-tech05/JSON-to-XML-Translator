@echo off
REM ============================================================
REM build.bat - Windows build script for the JSON to XML translator.
REM
REM Pipeline:
REM   1. JFlex   src\json2xml\scanner.flex   ->  Scanner.java
REM   2. CUP     src\json2xml\parser.cup     ->  parser.java + sym.java
REM   3. javac   *.java                      ->  build\json2xml\*.class
REM ============================================================

setlocal

set ROOT=%~dp0
set LIB=%ROOT%lib
set SRC=%ROOT%src\json2xml
set BUILD=%ROOT%build

if not exist "%BUILD%" mkdir "%BUILD%"

echo [1/3] Running JFlex on scanner.flex ...
java -cp "%LIB%\jflex.jar;%LIB%\java-cup-runtime.jar" jflex.Main -d "%SRC%" "%SRC%\scanner.flex"
if errorlevel 1 goto :error

echo [2/3] Running CUP on parser.cup ...
java -jar "%LIB%\java-cup.jar" -destdir "%SRC%" -package json2xml -parser parser -symbols sym -interface "%SRC%\parser.cup"
if errorlevel 1 goto :error

echo [3/3] Compiling Java sources ...
REM Change to source directory so javac can find .java files
cd /d "%SRC%"
javac -d "%BUILD%" -cp "%LIB%\java-cup-runtime.jar" *.java
if errorlevel 1 goto :error

cd /d "%ROOT%"

echo.
echo Build succeeded. Run a test with:
echo     json2xml.bat ^< tests\test1.json
exit /b 0

:error
cd /d "%ROOT%"
echo.
echo BUILD FAILED.
exit /b 1