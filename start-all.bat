@echo off
setlocal

rem ============================================================
rem  Chuzhou ICH - One-click Start
rem ============================================================

set "JAVA_HOME=C:\Users\32014\dev\tools\jdk\jdk-17.0.2"
set "MAVEN_HOME=C:\Users\32014\dev\tools\maven\apache-maven-3.9.9"
set "MYSQL_EXE=C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
if not defined DB_USERNAME set "DB_USERNAME=root"
if not defined DB_PASSWORD set "DB_PASSWORD=123456"
if not defined JWT_SECRET set "JWT_SECRET=chuzhou-ich-local-development-secret-0123456789"
if not defined SERVER_PORT set "SERVER_PORT=8081"

echo ============================================================
echo   Chuzhou ICH - One-click Start
echo ============================================================
echo.

rem --- 1. Check tools ---
if not exist "%JAVA_HOME%\bin\java.exe" (
    echo [ERROR] JDK 17 not found: %JAVA_HOME%
    pause
    exit /b 1
)
if not exist "%MAVEN_HOME%\bin\mvn.cmd" (
    echo [ERROR] Maven not found: %MAVEN_HOME%
    pause
    exit /b 1
)

set "PATH=%JAVA_HOME%\bin;%MAVEN_HOME%\bin;%PATH%"

rem --- 2. Check database ---
echo [1/3] Checking database connection...
if exist "%MYSQL_EXE%" (
    "%MYSQL_EXE%" -uroot -p%DB_PASSWORD% -e "SELECT 1 FROM cz_ich.region LIMIT 1;" >nul 2>&1
    if errorlevel 1 (
        echo [WARN] Cannot connect to database cz_ich. Run init-db.bat first.
    ) else (
        echo        Database connection OK.
    )
) else (
    echo [WARN] mysql client not found, skip database check.
)
echo.

rem --- 3. Start backend ---
echo [2/3] Starting backend on port %SERVER_PORT% ...
start "cz-ich-backend" "%~dp0run-backend.bat"
echo        Backend window opened.
echo.

rem --- 4. Start frontend ---
echo [3/3] Starting admin web on port 5173 ...
start "cz-ich-admin" "%~dp0run-frontend.bat"
echo        Admin web window opened.
echo.

echo ============================================================
echo   Admin web  http://localhost:5173   (admin / admin123)
echo   Backend    http://localhost:%SERVER_PORT%
echo   API docs   http://localhost:%SERVER_PORT%/doc.html
echo.
echo   Stop: run stop-all.bat
echo ============================================================
pause
endlocal
