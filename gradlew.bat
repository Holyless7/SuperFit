@echo off
setlocal
cd /d "%~dp0"
set "JAR=%~dp0gradle\wrapper\gradle-wrapper.jar"
if not exist "%JAR%" (
  powershell -NoProfile -Command "$ErrorActionPreference='Stop'; Invoke-WebRequest -UseBasicParsing 'https://raw.githubusercontent.com/gradle/gradle/v8.9.0/gradle/wrapper/gradle-wrapper.jar' -OutFile '%JAR%.tmp'; Move-Item -Force '%JAR%.tmp' '%JAR%'"
  if errorlevel 1 exit /b 1
)
set "JAVA=java"
if defined JAVA_HOME set "JAVA=%JAVA_HOME%\bin\java.exe"
"%JAVA%" -classpath "%JAR%" org.gradle.wrapper.GradleWrapperMain %*
exit /b %ERRORLEVEL%
