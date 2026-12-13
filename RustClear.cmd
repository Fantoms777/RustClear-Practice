@echo off
setlocal
cd /d "%~dp0" || exit /b 1
if not exist "server\target\release\RustClear.exe" (
    echo Run bash setup.sh in Git Bash first. See README.md for requirements.
    pause
    exit /b 1
)
cd server || exit /b 1
"target\release\RustClear.exe" %*
if errorlevel 1 (
    echo The server stopped with an error.
    pause
    exit /b 1
)
