@echo off
title AccidentGuard - Backend Server
color 0A
echo ============================================================
echo    ACCIDENTGUARD BACKEND SERVER STARTUP
echo ============================================================
echo.

REM Step 1: Check MySQL status
echo [1/3] Checking MySQL status (Port 3306)...
netstat -ano | findstr /R ":3306[ ]" >nul 2>&1
if errorlevel 1 (
    echo      [INFO] Attempting to start MySQL via XAMPP...
    if exist "D:\xampp\mysql_start.bat" (
        start /min "" "D:\xampp\mysql_start.bat"
        timeout /t 2 >nul
    ) else (
        net start mysql >nul 2>&1
    )
    netstat -ano | findstr /R ":3306[ ]" >nul 2>&1
    if errorlevel 1 (
        echo      [NOTE] Please ensure MySQL is started in your XAMPP Control Panel.
    ) else (
        echo      [OK] MySQL started successfully.
    )
) else (
    echo      [OK] MySQL is already running.
)

echo.
echo [2/3] Starting FastAPI Backend Server...
echo      Binding on 0.0.0.0:8000 (accessible locally and via Wi-Fi)
echo.

REM Step 2: Launch the backend using the local venv
cd /d "%~dp0backend"

if exist "venv\Scripts\uvicorn.exe" (
    echo ============================================================
    echo   Backend running at:
    echo     Local PC:  http://localhost:8000
    echo     API Docs:  http://localhost:8000/docs
    echo     Phone:     http://192.168.1.37:8000
    echo ============================================================
    echo.
    echo   [3/3] Keep this window open while using the Android app!
    echo   Press Ctrl+C to stop the server.
    echo.
    venv\Scripts\uvicorn.exe app.main:app --host 0.0.0.0 --port 8000 --reload
) else (
    echo [ERROR] Virtual environment not found at backend\venv.
    echo Please run: python -m venv venv and pip install -r requirements.txt
    pause
)
