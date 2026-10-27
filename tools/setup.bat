@echo off
REM Quick setup for RDGS on Windows.
setlocal
cd /d "%~dp0.."

echo [1/2] Export APK resources...
python tools\export_apk_resources.py
if errorlevel 1 exit /b 1

echo.
echo [2/2] Done. Open this folder in Android Studio and Build APK.
echo   %CD%
endlocal
