@echo off
chcp 65001 >nul
if not exist bin mkdir bin
javac -encoding UTF-8 -d bin -cp "lib\*" src\vn\phongkham\*.java
if errorlevel 1 goto :eof
if exist src\vn\phongkham\resources xcopy /E /I /Y src\vn\phongkham\resources\* bin\vn\phongkham\resources\ >nul
java -Dfile.encoding=UTF-8 -cp "bin;lib\*" vn.phongkham.Main
