
@echo off
setlocal EnableExtensions
cd /d "%~dp0"

echo ================================================
echo ColdChain 360 - Local Backend Startup
echo ================================================

if not defined DB_PASSWORD set /p "DB_PASSWORD=Enter MySQL password:Piyush@1006"
if not defined JWT_SECRET set /p "JWT_SECRET=Enter Base64 JWT secret:RaS1B0Q/6N4QimOLDua9xrNDCjy7bLTE3FOUyw3jGO8="

if not defined DB_PASSWORD goto missing_db
if not defined JWT_SECRET goto missing_jwt

set "DB_URL=jdbc:mysql://localhost:3306/coldchain360_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
set "DB_USERNAME=root"
set "CORS_ALLOWED_ORIGINS=http://localhost:5173"
set "REGISTRATION_ENABLED=true"
set "DDL_AUTO=update"

echo Starting ColdChain 360 backend...
mvn spring-boot:run
goto end

:missing_db
echo ERROR: DB_PASSWORD is missing.
goto end

:missing_jwt
echo ERROR: JWT_SECRET is missing.
goto end

:end
endlocal
