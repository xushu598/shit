@echo off
set "ADMIN_DIR=%~dp0admin-web"
if not exist "%ADMIN_DIR%\node_modules" (
    echo First run: installing dependencies...
    pushd "%ADMIN_DIR%"
    call npm install
    popd
)
cd /d "%ADMIN_DIR%"
npm run dev
