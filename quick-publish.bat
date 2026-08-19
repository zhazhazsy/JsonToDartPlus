@echo off
REM Quick Publish Script for JsonToDartPlus
REM This script builds and publishes the plugin without running verifyPlugin

echo ========================================
echo JsonToDartPlus - Quick Publish Script
echo ========================================
echo.

REM Check if PUBLISH_TOKEN is provided as argument or environment variable
if "%1"=="" (
    if "%PUBLISH_TOKEN%"=="" (
        echo [ERROR] PUBLISH_TOKEN environment variable is not set!
        echo.
        echo Usage:
        echo   Option 1: quick-publish.bat YOUR_TOKEN_HERE
        echo   Option 2: set PUBLISH_TOKEN=your_token ^&^& quick-publish.bat
        echo   Option 3: $env:PUBLISH_TOKEN="your_token" (PowerShell)
        echo.
        pause
        exit /b 1
    )
) else (
    set PUBLISH_TOKEN=%1
)

echo [1/3] Cleaning previous build...
call gradlew.bat clean --quiet
if errorlevel 1 (
    echo [ERROR] Clean failed!
    pause
    exit /b 1
)

echo.
echo [2/3] Building plugin...
call gradlew.bat buildPlugin --no-configuration-cache --quiet
if errorlevel 1 (
    echo [ERROR] Build failed!
    pause
    exit /b 1
)

echo.
echo [3/3] Publishing plugin to JetBrains Marketplace...
call gradlew.bat publishPlugin --no-configuration-cache
if errorlevel 1 (
    echo.
    echo [WARNING] Publish may have failed or was cancelled.
    echo You can manually upload the plugin file:
    echo   build\distributions\JsonToDartPlus-1.0.0.zip
    echo.
    pause
    exit /b 1
)

echo.
echo ========================================
echo [SUCCESS] Plugin published successfully!
echo ========================================
echo.
echo Plugin file location:
echo   build\distributions\JsonToDartPlus-1.0.0.zip
echo.
pause
