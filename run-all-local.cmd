@echo off
set "ROOT=%~dp0"
start "ColdChain360 Backend" cmd /k "cd /d ""%ROOT%coldchain360"" && run-local.cmd"
start "ColdChain360 Frontend" cmd /k "cd /d ""%ROOT%frontend"" && if not exist node_modules npm install && npm run dev"
echo Backend and frontend terminals launched. Frontend: http://localhost:5173
