@echo off
setlocal
title HackerMaze - logic test
set "ROOT=%~dp0"
set "LOG=%ROOT%logs\run.log"
if not exist "%ROOT%logs" mkdir "%ROOT%logs" 2>nul
> "%LOG%" echo HackerMaze logic test log
>> "%LOG%" echo Date: %DATE% %TIME%

cls
echo ============================================================
echo     H A C K E R   M A Z E   -   logic test
echo ============================================================
echo.
echo   Checks the stack, queue, linked list, undo, the guard patrol
echo   and the full win route. No game window opens.
echo.

call "%ROOT%_setup.bat"
if errorlevel 1 goto setup_failed

echo.
echo  Running the tests ...
echo.
pushd "%ROOT%."
"%JDK%\bin\java.exe" -cp out LogicTest
set "RC=%ERRORLEVEL%"
popd
echo.
if not "%RC%"=="0" goto test_failed
echo  ALL TESTS PASSED.
echo.
pause
exit /b 0

:test_failed
echo  PROBLEM: a test failed (code %RC%). The output is above.
echo  Log file: %LOG%
echo.
pause
exit /b 1

:setup_failed
echo.
echo  PROBLEM: setup did not finish. See %LOG%
echo.
pause
exit /b 1
