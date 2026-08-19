@echo off
REM Build Script for JsonToDartPlus
REM This script builds the plugin without running verifyPlugin

echo ========================================
echo JsonToDartPlus - Build Script
echo ========================================
echo.

echo [1/2] Cleaning previous build...
call gradlew.bat clean --quiet
if errorlevel 1 (
    echo [ERROR] Clean failed!
    pause
    exit /b 1
)

echo.
echo [2/2] Building plugin...
call gradlew.bat buildPlugin --no-configuration-cache
if errorlevel 1 (
    echo [ERROR] Build failed!
    pause
    exit /b 1
)

echo.
echo ========================================
echo [SUCCESS] Plugin built successfully!
echo ========================================
echo.
echo Plugin file location:
echo   build\distributions\JsonToDartPlus-1.0.0.zip
echo.
echo Next steps:
echo   1. Set PUBLISH_TOKEN environment variable
echo   2. Run: quick-publish.bat
echo   OR
echo   3. Manually upload to https://plugins.jetbrains.com
echo.
pause
