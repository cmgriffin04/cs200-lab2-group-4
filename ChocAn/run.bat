@echo off
cd /d "%~dp0"
javac --release 17 -d out src\*.java
if errorlevel 1 goto fail
java -cp out MainMenu
if errorlevel 1 goto fail
exit /b 0
:fail
echo Build or launch failed. Install JDK 17 or newer and check java and javac on PATH.
pause
exit /b 1
