@echo off
echo ========================================
echo   TRACKER DE FILMS ET SERIES
echo   Lancement de l'application...
echo ========================================
echo.

REM Vérifie que Maven est installé
where mvn >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo [ERREUR] Maven n'est pas installé ou pas dans le PATH
    echo.
    echo Téléchargez Maven sur : https://maven.apache.org/download.cgi
    echo.
    pause
    exit /b 1
)

REM Vérifie que Java est installé
where java >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo [ERREUR] Java n'est pas installé ou pas dans le PATH
    echo.
    echo Téléchargez Java 21 sur : https://adoptium.net/
    echo.
    pause
    exit /b 1
)

echo [OK] Java détecté
java -version
echo.

echo [OK] Maven détecté
mvn -version
echo.

echo Lancement de l'application...
echo.

mvn javafx:run

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [ERREUR] L'application n'a pas pu démarrer
    echo Vérifiez les messages d'erreur ci-dessus.
    echo.
)

pause
