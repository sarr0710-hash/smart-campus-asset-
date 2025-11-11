@echo off
echo Compiling Web Server...
if not exist bin mkdir bin
"C:\Program Files\Java\jdk-25\bin\javac.exe" -d bin -sourcepath src src\com\smartcampus\model\*.java src\com\smartcampus\manager\*.java src\com\smartcampus\service\*.java src\com\smartcampus\web\*.java
if %errorlevel% == 0 (
    echo Compilation successful!
    echo.
    echo Starting web server on port 8081...
    java -cp bin com.smartcampus.web.WebServer 8081
) else (
    echo Compilation failed!
    pause
)

