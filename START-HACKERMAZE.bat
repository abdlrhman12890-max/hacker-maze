@echo off
setlocal
title HackerMaze
set "ROOT=%~dp0"
set "LOG=%ROOT%logs\run.log"
if not exist "%ROOT%logs" mkdir "%ROOT%logs" 2>nul
> "%LOG%" echo HackerMaze launcher log
>> "%LOG%" echo Date: %DATE% %TIME%
>> "%LOG%" echo Windows: %OS% %PROCESSOR_ARCHITECTURE%

cls
echo ============================================================
echo     H A C K E R   M A Z E
echo ============================================================
echo.
echo   First time: this window sets everything up by itself.
echo   After that it opens the game straight away.
echo.
echo   Keep this window open while you play.
echo   Closing it closes the game.
echo.

call "%ROOT%_setup.bat"
if errorlevel 1 goto setup_failed

echo.
echo  Opening the game window ...
echo.
pushd "%ROOT%."
"%JDK%\bin\java.exe" -cp out MainApp >> "%LOG%" 2>&1
set "RC=%ERRORLEVEL%"
popd

if not "%RC%"=="0" goto game_failed
echo.
echo  Game closed.
echo.
pause
exit /b 0

:game_failed
echo.
echo  PROBLEM: the game closed with an error (code %RC%).
echo  The error text is in this log file:
echo    %LOG%
echo.
type "%LOG%"
echo.
echo  Send that file to your assistant and it can be fixed.
echo.
pause
exit /b 1

:setup_failed
echo.
echo  PROBLEM: setup did not finish.
echo  Details are in this log file:
echo    %LOG%
echo.
echo  Send that file to your assistant and it can be fixed.
echo.
pause
exit /b 1
