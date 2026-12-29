@echo off
rem Compile puis lance le backend Java. Usage : run.bat
cd /d "%~dp0"
if not exist out mkdir out
javac -encoding UTF-8 -cp "lib/*" -d out src\main\java\com\studyplan\backend\*.java
if errorlevel 1 exit /b 1
java -Dfile.encoding=UTF-8 -cp "out;lib/*" com.studyplan.backend.Main
