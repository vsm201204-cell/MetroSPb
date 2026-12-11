@echo off
chcp 65001 >nul
setlocal
cd /d "%~dp0"
chcp 65001 >nul
call gradlew.bat run
if errorlevel 1 (
 echo Launch failed. Check JDK 21, JAVA_HOME and Gradle output.
 pause
 exit /b 1
)
