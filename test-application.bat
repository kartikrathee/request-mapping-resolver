@echo off
echo ========================================
echo Advanced Spring MVC Request Mapping Demo
echo ========================================
echo.

echo Starting Spring Boot application...
start /B mvn spring-boot:run
echo Waiting for application to start...
timeout /t 15 /nobreak > nul

echo.
echo ========================================
echo Testing Advanced Request Mapping Features
echo ========================================
echo.

echo 1. Path Variable Mapping - GET /api/users/1
curl -X GET http://localhost:8080/api/users/1
echo.
echo.

echo 2. Request Parameter Mapping - GET /api/orders?sort=desc&status=completed
curl -X GET "http://localhost:8080/api/orders?sort=desc&status=completed"
echo.
echo.

echo 3. Request Header Mapping - GET /api/status with X-Client-Version header
curl -X GET http://localhost:8080/api/status -H "X-Client-Version: 1.2"
echo.
echo.

echo 4. Combined Mapping - Path Variable + Request Param + Header
curl -X GET "http://localhost:8080/api/users/1/orders?sort=desc&limit=3" -H "X-Client-Version: 1.2"
echo.
echo.

echo 5. Conditional Header Mapping - Admin endpoint
curl -X GET http://localhost:8080/api/admin/status -H "X-Admin-Token: admin123"
echo.
echo.

echo 6. Multiple Path Variables - GET /api/users/1/profile/settings
curl -X GET http://localhost:8080/api/users/1/profile/settings
echo.
echo.

echo ========================================
echo All tests completed! Press any key to stop the application...
echo ========================================
pause > nul

echo Stopping Spring Boot application...
taskkill /F /IM java.exe > nul 2>&1
echo Application stopped.
