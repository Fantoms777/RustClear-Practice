@echo off
setlocal
cd /d "%~dp0" || exit /b 1
if exist "server\target\release\RustClear.exe" goto launch

rem Use Git Bash, not the Windows Subsystem for Linux bash shim.
set "gitbash=%ProgramFiles%\Git\bin\bash.exe"
if not exist "%gitbash%" set "gitbash=%LocalAppData%\Programs\Git\bin\bash.exe"
if not exist "%gitbash%" (
    echo Open Git Bash in this folder and run bash setup.sh first.
    goto failed
)
"%gitbash%" setup.sh
if errorlevel 1 goto failed

:launch
cd server || goto failed
echo Minecraft Java 1.8.9  ^|  127.0.0.1:4972  ^|  Ctrl+C to stop
"target\release\RustClear.exe" %*
if errorlevel 1 goto failed
exit /b 0

:failed
echo See the setup and troubleshooting steps in README.md.
pause
exit /b 1
