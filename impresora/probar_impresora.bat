@echo off
setlocal
cd /d "%~dp0"
echo Cierra la app de la impresora en el celular (o apaga su Bluetooth) y enciende la impresora.
echo.
venv\Scripts\python.exe print.py -d MXW01 -b mean-threshold prueba.png
echo.
pause
