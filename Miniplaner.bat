@echo off
echo ------------------------------------------------------------------------------------
echo  Miniplaner-Programm Start                                                                     
echo ------------------------------------------------------------------------------------
echo  Beendigung - normal : durch Menu "Datei" + "Schliessen"                         
echo             - abnormal (Notfall) : durch Ctrl + C                                   
echo ------------------------------------------------------------------------------------

rem Bei einer Kopie auf den Desktop hier den Projektpfad eintragen, z. B.:
rem set "MINIPLANER_DIR=C:\Pfad\zu\Miniplaner"
if not defined MINIPLANER_DIR set "MINIPLANER_DIR=%~dp0"

where java >nul 2>nul
if errorlevel 1 (
    echo Fehler: Java wurde nicht gefunden. Bitte Java installieren und PATH pruefen.
    pause
    exit /b 1
)
where javac >nul 2>nul
if errorlevel 1 (
    echo Fehler: Der Java-Compiler wurde nicht gefunden. Bitte ein JDK installieren.
    pause
    exit /b 1
)

if not exist "%MINIPLANER_DIR%\bin" (
    echo "bin" wurde nicht gefunden. Kompiliere das Programm ...
    mkdir "%MINIPLANER_DIR%\bin"
    if errorlevel 1 (
        echo Fehler: Das Verzeichnis "bin" konnte nicht erstellt werden.
        pause
        exit /b 1
    )
    javac -encoding UTF-8 -d "%MINIPLANER_DIR%\bin" "%MINIPLANER_DIR%\src\*.java"
    if errorlevel 1 (
        echo Fehler: Das Programm konnte nicht kompiliert werden.
        pause
        exit /b 1
    )
)

if not exist "%MINIPLANER_DIR%\bin\Daten" mkdir "%MINIPLANER_DIR%\bin\Daten"
for %%f in (Minies.txt Ansicht.txt Einstellungen.txt Standardmessen.txt) do (
    if not exist "%MINIPLANER_DIR%\bin\Daten\%%f" (
        copy /Y "%MINIPLANER_DIR%\Daten-Vorlagen\%%f" "%MINIPLANER_DIR%\bin\Daten\%%f" >nul
        if errorlevel 1 (
            echo Fehler: Die Vorlage "Daten-Vorlagen\%%f" konnte nicht kopiert werden.
            pause
            exit /b 1
        )
    )
)

pushd "%MINIPLANER_DIR%\bin"
if errorlevel 1 (
    echo Fehler: Das Verzeichnis "bin" konnte nicht geoeffnet werden.
    pause
    exit /b 1
)
java Miniplaner
set "exitcode=%errorlevel%"
popd
exit /b %exitcode%