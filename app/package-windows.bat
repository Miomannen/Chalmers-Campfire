@echo off
rem Builds a Windows installer for Campfire with jpackage. Run it on Windows.
rem The installer bundles its own Java runtime, so the receiver does not need Java.
rem
rem Usage: package-windows.bat [exe, msi or app-image]   (default: exe)
rem   exe        Installer with Start menu and desktop shortcuts, needs the WiX Toolset
rem   msi        Same as exe, as an .msi file, needs the WiX Toolset
rem   app-image  A folder that runs without installing: dist\Campfire\Campfire.exe
rem
rem Install the WiX Toolset 3 with:  winget install WiXToolset.WiXToolset
rem It may ask to turn on .NET Framework 3.5 first.
setlocal
cd /d "%~dp0"

set "TYPE=%~1"
if "%TYPE%"=="" set "TYPE=exe"
set "NAME=Campfire"
set "JAR=studentcommunicationapp.jar"
set "MAIN_CLASS=cse.chalmers.grou05.studentcommunicationapp.Launcher"
rem Keep this id the same between versions, so a new installer replaces the old installation.
set "UPGRADE_UUID=27197482-23ee-48f8-80c0-3c4346a1b00b"

where jpackage >nul 2>nul
if errorlevel 1 goto nojdk

if "%TYPE%"=="app-image" goto build
rem The WiX 3 installer does not put WiX on PATH, so look in its default folder too.
for /d %%d in ("%ProgramFiles(x86)%\WiX Toolset v3*") do if exist "%%d\bin\candle.exe" set "PATH=%%d\bin;%PATH%"
where candle.exe >nul 2>nul && goto build
where wix.exe >nul 2>nul && goto build
goto nowix

:build
rem The version is set in one place: the version tag in pom.xml. Raise it before building an installer
rem for a new release, or installing it will not replace the installed version.
set "VERSION="
for /f "delims=" %%v in ('call mvnw.cmd -q help:evaluate -Dexpression^=project.version -DforceStdout') do set "VERSION=%%v"
echo %VERSION%| findstr /r /x "[0-9][0-9]*\.[0-9][0-9]*\.[0-9][0-9]*" >nul
if errorlevel 1 goto badversion
echo Building %NAME% %VERSION%

call mvnw.cmd -q clean package -DskipTests
if errorlevel 1 goto fail

rem jpackage copies everything in --input into the app, so give it only the jar.
if exist target\jpackage-input rmdir /s /q target\jpackage-input
if exist dist rmdir /s /q dist
mkdir target\jpackage-input
mkdir dist
copy /y "target\%JAR%" target\jpackage-input >nul
if errorlevel 1 goto fail

set "INSTALLER_ARGS="
if not "%TYPE%"=="app-image" set "INSTALLER_ARGS=--win-shortcut --win-menu --win-menu-group %NAME% --win-per-user-install --win-dir-chooser --win-upgrade-uuid %UPGRADE_UUID%"

jpackage --type %TYPE% ^
  --input target\jpackage-input ^
  --main-jar "%JAR%" ^
  --main-class %MAIN_CLASS% ^
  --name %NAME% ^
  --app-version %VERSION% ^
  --vendor "Group 05" ^
  --description "Chat app for students" ^
  --icon packaging\campfire.ico ^
  --dest dist ^
  %INSTALLER_ARGS%
if errorlevel 1 goto fail

echo Done:
dir /b dist
goto end

:nojdk
echo jpackage not found. Install JDK 25, for example from https://adoptium.net,
echo and tick "Add to PATH" in the installer. Then open a new terminal.
goto fail

:badversion
echo The version in pom.xml is "%VERSION%". Installers need three numbers, such as 1.2.0.
goto fail

:nowix
echo The WiX Toolset is needed to build an .exe or .msi installer. Install it with:
echo   winget install WiXToolset.WiXToolset
echo and open a new terminal. Or build a folder that needs no installing with:
echo   package-windows.bat app-image
goto fail

:fail
echo Packaging failed.
if "%~1"=="" pause
exit /b 1

:end
if "%~1"=="" pause
endlocal
