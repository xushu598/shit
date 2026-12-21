@echo off
setlocal

rem ============================================================
rem  Chuzhou ICH - Initialize database
rem  Runs schema.sql + data.sql (rebuilds all tables)
rem ============================================================

set "MYSQL_EXE=C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
if "%DB_PASSWORD%"=="" set "DB_PASSWORD=123456"

if not exist "%MYSQL_EXE%" (
    echo [ERROR] mysql client not found: %MYSQL_EXE%
    pause
    exit /b 1
)

echo About to initialize database cz_ich (all tables will be dropped and recreated)...
echo Make sure MySQL is running, root password is %DB_PASSWORD%
echo.
set /p CONFIRM=Continue? (Y/N):
if /i not "%CONFIRM%"=="Y" (
    echo Cancelled.
    pause
    exit /b 0
)

echo Running schema.sql ...
"%MYSQL_EXE%" -uroot -p%DB_PASSWORD% --default-character-set=utf8mb4 < "%~dp0sql\schema.sql"
if errorlevel 1 (
    echo [ERROR] schema.sql failed.
    pause
    exit /b 1
)

echo Running data.sql ...
"%MYSQL_EXE%" -uroot -p%DB_PASSWORD% --default-character-set=utf8mb4 < "%~dp0sql\data.sql"
if errorlevel 1 (
    echo [ERROR] data.sql failed.
    pause
    exit /b 1
)

for %%f in ("%~dp0sql\*_incremental.sql") do (
    echo Running %%~nxf ...
    "%MYSQL_EXE%" -uroot -p%DB_PASSWORD% --default-character-set=utf8mb4 < "%%f"
    if errorlevel 1 (
        echo [ERROR] %%~nxf failed.
        pause
        exit /b 1
    )
)

echo.
echo Database initialized!
echo Admin account will be auto-created on first backend start (admin / admin123)
pause
endlocal
