@echo off
setlocal
cd /d "%~dp0"
echo === Instalando la impresora MXW01 (una sola vez) ===
if not exist venv\Scripts\python.exe (
  py -3.12 -m venv venv 2>nul
)
if not exist venv\Scripts\python.exe (
  py -3 -m venv venv 2>nul
)
if not exist venv\Scripts\python.exe (
  python -m venv venv
)
if not exist venv\Scripts\python.exe (
  echo No se pudo crear el entorno de Python.
  pause
  exit /b 1
)
venv\Scripts\python.exe -m pip install --upgrade pip
venv\Scripts\python.exe -m pip install -r requirements.txt
if errorlevel 1 (
  echo ERROR al instalar las librerias.
  pause
  exit /b 1
)
echo.
echo Listo. Ahora ejecuta probar_impresora.bat con la impresora encendida.
pause
