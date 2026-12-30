@echo off
setlocal
cd /d "%~dp0"

if not defined JAVA_HOME if exist "%USERPROFILE%\tools\jdk21\jdk-21.0.13.1+2\bin\java.exe" set "JAVA_HOME=%USERPROFILE%\tools\jdk21\jdk-21.0.13.1+2"
if exist "%USERPROFILE%\tools\maven\apache-maven-3.9.9\bin\mvn.cmd" set "PATH=%USERPROFILE%\tools\maven\apache-maven-3.9.9\bin;%PATH%"
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"

if not exist "target\autoTab-1.0.0.jar" (
    echo JAR nao encontrado. Compilando autoTab...
    call mvn -B -q -DskipTests package
    if errorlevel 1 (
        echo Falha ao compilar. Verifique se o Java 21 e o Maven estao instalados.
        pause
        exit /b 1
    )
)

start "" javaw -jar "target\autoTab-1.0.0.jar"
endlocal
