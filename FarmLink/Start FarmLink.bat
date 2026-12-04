@echo off
setlocal
cd /d "%~dp0"
where py >nul 2>nul
if %errorlevel%==0 (
  start "FarmLink Server" /min cmd /c "py -m http.server 8000 --bind 127.0.0.1"
) else (
  where python >nul 2>nul
  if %errorlevel%==0 (
    start "FarmLink Server" /min cmd /c "python -m http.server 8000 --bind 127.0.0.1"
  ) else (
    echo Python is required to launch FarmLink this way.
    echo Install Python, then double-click this file again.
    pause
    exit /b 1
  )
)
timeout /t 2 >nul
start "" http://127.0.0.1:8000/index.html
endlocal
