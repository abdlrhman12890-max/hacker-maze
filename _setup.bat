@echo off
rem ------------------------------------------------------------------
rem  HackerMaze - shared setup. Called by START-HACKERMAZE.bat and
rem  RUN-LOGIC-TEST.bat. Do not double-click this file.
rem
rem  Finds or downloads a Java 21 JDK that already contains JavaFX,
rem  then compiles the game. Nothing is installed on the system:
rem  no admin rights, no registry changes, everything stays in this
rem  folder. Delete the folder and it is all gone.
rem ------------------------------------------------------------------

set "ROOT=%~dp0"
set "PROJECT=%ROOT%."
set "JDKROOT=%ROOT%jdk"
set "LOGDIR=%ROOT%logs"
set "LOG=%LOGDIR%run.log"
set "JDKZIP=%ROOT%jdk-download.zip"
set "JDKURL=https://cdn.azul.com/zulu/bin/zulu21.54.201-ca-fx-jdk21.0.13.1-win_x64.zip"
set "EXPECTSIZE=307859191"
set "EXPECTSHA=a2b6764a9762633dd66b0435685f36fa37f4dffacf1322545027f276d3654a99"
set "JDK="

if not exist "%LOGDIR%" mkdir "%LOGDIR%" 2>nul

if not exist "%PROJECT%\src\MainApp.java" goto no_project

rem ---------- 64-bit Windows only ----------
if /i "%PROCESSOR_ARCHITECTURE%"=="AMD64" goto arch_ok
if /i "%PROCESSOR_ARCHITEW6432%"=="AMD64" goto arch_ok
echo.
echo  PROBLEM: this launcher needs 64-bit Windows.
echo  This PC reports: %PROCESSOR_ARCHITECTURE%
echo SETUP FAILED: not 64-bit Windows >> "%LOG%"
exit /b 1
:arch_ok

rem ---------- is Java already here? ----------
if not exist "%JDKROOT%" goto download
for /d %%D in ("%JDKROOT%\*") do if exist "%%~D\bin\javac.exe" set "JDK=%%~D"
if not defined JDK goto download
"%JDK%\bin\java.exe" --list-modules 2>nul | findstr /c:"javafx.controls" >nul
if errorlevel 1 set "JDK="
if not defined JDK goto download
echo  [1/3] Java 21 with JavaFX is already here, no download needed.
goto compile

rem ---------- download ----------
:download
echo  [1/3] Java 21 with JavaFX is not here yet. Downloading it now.
echo        Size: about 300 MB. This happens once only.
echo        Slow internet is fine. If the download stops, just run this
echo        file again and it continues from where it stopped.
echo.
echo [1/3] downloading Java >> "%LOG%"
set "TRY=0"

:try_download
set /a TRY+=1
if %TRY% gtr 4 goto dl_failed
echo        Download attempt %TRY% of 4 ...
if %TRY%==4 del /q "%JDKZIP%" 2>nul
where curl.exe >nul 2>&1
if errorlevel 1 goto dl_powershell
curl.exe -L --fail -C - --retry 2 --retry-delay 3 --connect-timeout 30 --speed-limit 1024 --speed-time 60 -o "%JDKZIP%" "%JDKURL%"
goto dl_verify

:dl_powershell
powershell -NoProfile -ExecutionPolicy Bypass -Command "$ProgressPreference='SilentlyContinue'; try { Invoke-WebRequest -Uri '%JDKURL%' -OutFile '%JDKZIP%' -UseBasicParsing -TimeoutSec 3600 } catch { Write-Host $_.Exception.Message; exit 1 }"
if errorlevel 1 goto dl_retry

:dl_verify
set "ZIPSIZE="
for %%A in ("%JDKZIP%") do set "ZIPSIZE=%%~zA"
if not "%ZIPSIZE%"=="%EXPECTSIZE%" goto dl_retry
where certutil.exe >nul 2>&1
if errorlevel 1 goto extract
certutil.exe -hashfile "%JDKZIP%" SHA256 > "%ROOT%jdk-download.sha256" 2>nul
findstr /i /c:"%EXPECTSHA%" "%ROOT%jdk-download.sha256" >nul
if errorlevel 1 goto dl_bad_hash
del /q "%ROOT%jdk-download.sha256" 2>nul
goto extract

:dl_bad_hash
echo        The file arrived damaged. Deleting it and starting over.
echo Download damaged, restarting >> "%LOG%"
del /q "%JDKZIP%" 2>nul
del /q "%ROOT%jdk-download.sha256" 2>nul
goto dl_retry

:dl_retry
echo        That attempt did not finish. Trying again.
echo Download attempt %TRY% failed >> "%LOG%"
goto try_download

:dl_failed
echo.
echo  PROBLEM: Java could not be downloaded after 4 attempts.
echo  Check the internet connection and run this file again.
echo SETUP FAILED: download failed >> "%LOG%"
exit /b 1

rem ---------- unpack ----------
:extract
echo.
echo  [2/3] Unpacking Java ...
echo [2/3] unpacking Java >> "%LOG%"
if not exist "%JDKROOT%" mkdir "%JDKROOT%" 2>nul
where tar.exe >nul 2>&1
if errorlevel 1 goto extract_powershell
tar.exe -xf "%JDKZIP%" -C "%JDKROOT%" 2>>"%LOG%"
if errorlevel 1 goto extract_powershell
goto extract_check

:extract_powershell
powershell -NoProfile -ExecutionPolicy Bypass -Command "try { Expand-Archive -LiteralPath '%JDKZIP%' -DestinationPath '%JDKROOT%' -Force } catch { Write-Host $_.Exception.Message; exit 1 }" 2>>"%LOG%"

:extract_check
set "JDK="
for /d %%D in ("%JDKROOT%\*") do if exist "%%~D\bin\javac.exe" set "JDK=%%~D"
if not defined JDK goto extract_failed
"%JDK%\bin\java.exe" --list-modules 2>nul | findstr /c:"javafx.controls" >nul
if errorlevel 1 goto extract_failed
del /q "%JDKZIP%" 2>nul
echo        Java is ready.
goto compile

:extract_failed
echo.
echo  PROBLEM: the downloaded Java could not be unpacked.
echo  Delete the items named jdk and jdk-download.zip in this folder,
echo  then run this file again.
echo SETUP FAILED: unpack failed >> "%LOG%"
exit /b 1

rem ---------- compile ----------
:compile
echo.
echo  [3/3] Compiling the game ...
echo [3/3] compiling the game >> "%LOG%"
if exist "%PROJECT%\out" rmdir /s /q "%PROJECT%\out" 2>nul
pushd "%PROJECT%"
if exist build-sources.txt del /q build-sources.txt
for %%F in (src\*.java) do echo %%F>> build-sources.txt
"%JDK%\bin\javac.exe" -encoding UTF-8 -d out @build-sources.txt >> "%LOG%" 2>&1
set "RC=%ERRORLEVEL%"
popd
if not "%RC%"=="0" goto compile_failed
if not exist "%PROJECT%\out\MainApp.class" goto compile_failed
echo        Compile OK.
exit /b 0

:compile_failed
echo.
echo  PROBLEM: the game did not compile.
echo  The compiler message is in this log file:
echo    %LOG%
echo.
type "%LOG%"
echo.
echo SETUP FAILED: compile failed >> "%LOG%"
exit /b 1

:no_project
echo.
echo  PROBLEM: the HackerMaze folder is not next to this file.
echo  Keep START-HACKERMAZE.bat, _setup.bat and the HackerMaze folder
echo  together in the same folder, then run it again.
echo SETUP FAILED: project folder missing >> "%LOG%"
exit /b 1
