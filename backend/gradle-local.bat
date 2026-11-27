@echo off
REM 直接使用本机 Gradle 8.14，无需 Wrapper 下载
setlocal
if not defined JAVA_HOME set "JAVA_HOME=D:\develop\env\jdks\21"
if not exist "%JAVA_HOME%\bin\java.exe" (
  echo ERROR: JDK 21 not found at D:\develop\env\jdks\21
  exit /b 1
)
set "PATH=%JAVA_HOME%\bin;%PATH%"
set "GRADLE_HOME=D:\develop\env\gradles\8.14"
"%GRADLE_HOME%\bin\gradle.bat" %*
