@echo off
REM Build helper for Windows — run from project root or double-click.
REM Usage examples:
REM   build.bat                -> runs the default task: assembleDebug
REM   build.bat assembleDebug  -> build debug APK
REM   build.bat installDebug   -> build and install on connected device
REM   build.bat clean          -> clean the project
+REM   build.bat <gradle args>   -> forwards any arguments to gradlew.bat
REM Notes:
REM   - This script runs the project's Gradle wrapper (`gradlew.bat`).
REM   - Ensure Java and Android SDK are installed and configured.
REM   - Run from the project root (double-clicking this file will cd there).
cd /d "%~dp0"
if "%~1"=="" (
  echo No task specified; running assembleDebug
  .\gradlew.bat assembleDebug
) else (
  .\gradlew.bat %*
)
pause
