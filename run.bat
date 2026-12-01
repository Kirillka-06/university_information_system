@echo off
rem run.bat - interactive mode;  run.bat demo\input.txt - demo
cd /d "%~dp0"
if exist out rmdir /s /q out
javac -encoding UTF-8 -d out -sourcepath src src\university\Main.java
if errorlevel 1 exit /b 1
java -cp out university.Main %*
