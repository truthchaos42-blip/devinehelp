@echo off
set "ADB=%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe"
if not exist "%ADB%" set "ADB=adb"

echo Checking for connected Android phone...
"%ADB%" devices -l
echo.

"%ADB%" reverse tcp:3000 tcp:3000
if errorlevel 1 (
  echo.
  echo No authorized Android phone found yet.
  echo 1. Plug your phone into this PC with a USB data cable.
  echo 2. On phone: Settings ^> About phone ^> tap Build number 7 times.
  echo 3. Settings ^> System ^> Developer options ^> turn ON "USB debugging".
  echo 4. Tap "Allow" on the phone popup, then run this file again.
  pause
  exit /b 1
)

"%ADB%" reverse tcp:11434 tcp:11434
echo.
echo ============================================================
echo   Phone bridge active!
echo   1. Make sure Devinehelp.lnk is open on your PC.
echo   2. On your phone, open Chrome and go to:
echo        http://localhost:3000
echo   3. Tap the Chrome menu (3 dots) ^> "Add to Home screen"
echo      to pin Devinehelp like an app icon on your phone.
echo ============================================================
pause
