@echo off
REM json2xml.bat - convenience wrapper to run the program on Windows.
REM Usage:  json2xml.bat [--ast] [--no-pretty] < input.json
setlocal
set ROOT=%~dp0
java -cp "%ROOT%build;%ROOT%lib\java-cup-runtime.jar" json2xml.Main %*
