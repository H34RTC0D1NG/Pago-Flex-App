@echo off
REM Genera el APK release firmado de PagoFlex.
REM Uso: deja esta carpeta (Firma-APK-PagoFlex) dentro del proyecto, al lado de gradlew.bat, y haz doble clic.
setlocal
set CARPETA=%~dp0
cd /d "%CARPETA%.."

if not exist gradlew.bat (
    echo No se encontro gradlew.bat. Copia la carpeta Firma-APK-PagoFlex dentro del proyecto.
    pause
    exit /b 1
)

echo Copiando la llave y keystore.properties a la raiz del proyecto...
copy /Y "%CARPETA%2-Llave\pagoflex-release.jks" . >nul
copy /Y "%CARPETA%2-Llave\keystore.properties" . >nul

echo Compilando el APK release firmado (puede tardar unos minutos)...
call gradlew.bat assembleRelease
if errorlevel 1 (
    echo.
    echo Error al compilar. Revisa los mensajes de arriba.
    pause
    exit /b 1
)

copy /Y "app\build\outputs\apk\release\app-release.apk" "%CARPETA%1-APK\PagoFlex-v1.0-release.apk" >nul
echo.
echo Listo. APK firmado en: %CARPETA%1-APK\PagoFlex-v1.0-release.apk
pause
