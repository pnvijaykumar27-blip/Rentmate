@echo off
cd /d "%~dp0"
echo ========================================================
echo   RentMate AI - Random Forest ML Service (Port 5000)
echo ========================================================
if exist "venv\Scripts\python.exe" (
    venv\Scripts\python.exe app.py
) else (
    "C:\Users\SCAD LAB\.cache\codex-runtimes\codex-primary-runtime\dependencies\python\python.exe" app.py
)
pause
