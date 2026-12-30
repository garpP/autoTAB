@echo off
setlocal
cd /d "%~dp0"

if not defined JAVA_HOME if exist "%USERPROFILE%\tools\jdk21\jdk-21.0.13.1+2\bin\java.exe" set "JAVA_HOME=%USERPROFILE%\tools\jdk21\jdk-21.0.13.1+2"
if exist "%USERPROFILE%\tools\maven\apache-maven-3.9.9\bin\mvn.cmd" set "PATH=%USERPROFILE%\tools\maven\apache-maven-3.9.9\bin;%PATH%"
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"

echo Compilando autoTab...
call mvn -B package
if errorlevel 1 (
    echo Falha na compilacao.
    pause
    exit /b 1
)
echo.
echo Pronto! JAR gerado em target\autoTab-1.0.0.jar
endlocal
