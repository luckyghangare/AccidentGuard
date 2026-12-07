@echo off
echo ===================================================
echo Building AccidentGuard Hospital Module Debug APK...
echo ===================================================
cd /d "%~dp0"
call gradlew.bat assembleDebug
if %errorlevel% equ 0 (
    echo.
    echo BUILD SUCCESSFUL!
    echo APK location: app\build\outputs\apk\debug\app-debug.apk
) else (
    echo.
    echo BUILD FAILED! Check errors above.
)
pause
