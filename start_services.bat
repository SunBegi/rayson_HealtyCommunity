@echo off
echo 启动健康社区平台服务...

echo.
echo 1. 启动后端服务...
cd health-platform-backend
start "后端服务" cmd /k "mvn spring-boot:run"

echo.
echo 2. 等待后端启动完成...
timeout /t 10 /nobreak > nul

echo.
echo 3. 启动前端服务...
cd ..\health-platform-frontend
start "前端服务" cmd /k "npm run dev"

echo.
echo 服务启动完成！
echo 后端地址: http://localhost:8080
echo 前端地址: http://localhost:5173
echo.
echo 按任意键退出...
pause > nul

