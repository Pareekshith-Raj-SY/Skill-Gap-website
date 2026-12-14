@echo off
rem Compiles and starts Skill GAP. Needs JDK 17+.
if exist out rmdir /s /q out
mkdir out
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt || exit /b 1
del sources.txt
copy src\skillgap\web\style.css out\skillgap\web\ >nul
java -cp out skillgap.Main %1
