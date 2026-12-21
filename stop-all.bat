@echo off
setlocal

rem ============================================================
rem  Chuzhou ICH - Stop all services
rem  Kills backend (8080) and frontend (5173)
rem ============================================================

echo Stopping Chuzhou ICH services...

rem Kill port 8080 (backend)
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":8080" ^| findstr "LISTENING"') do (
    echo Stop backend PID %%a
    taskkill /f /pid %%a >nul 2>&1
)

rem Kill port 5173 (frontend vite)
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":5173" ^| findstr "LISTENING"') do (
    echo Stop frontend PID %%a
    taskkill /f /pid %%a >nul 2>&1
)

echo All services stopped.
pause
endlocal
