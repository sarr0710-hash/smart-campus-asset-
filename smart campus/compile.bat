@echo off
echo Compiling Smart Campus Asset Tracker...
if not exist bin mkdir bin
javac -d bin -sourcepath src src\com\smartcampus\model\*.java src\com\smartcampus\manager\*.java src\com\smartcampus\service\*.java src\com\smartcampus\util\*.java src\com\smartcampus\SmartCampusAssetTracker.java
if %errorlevel% == 0 (
    echo Compilation successful!
    echo.
    echo To run the application, use: run.bat
) else (
    echo Compilation failed!
    pause
)

