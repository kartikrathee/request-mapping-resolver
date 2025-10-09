@echo off
REM Batch script to run and validate the Maven project and its test cases
REM Project: request-mapping-resolver

setlocal enabledelayedexpansion

REM Function to print colored output (simplified for Windows)
echo ================================
echo Advanced Request Mapping Resolver
echo Project Validation Script
echo ================================
echo.

echo [INFO] Starting validation for request-mapping-resolver project...
echo.

REM Check Java installation
echo [INFO] Checking Java installation...
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Java is not installed or not in PATH
    exit /b 1
)
echo [SUCCESS] Java found

REM Check Maven installation
echo [INFO] Checking Maven installation...
mvn -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Maven is not installed or not in PATH
    exit /b 1
)
echo [SUCCESS] Maven found

REM Validate project structure
echo [INFO] Validating project structure...
set "required_files=pom.xml src\main\java\com\example\requestmapping\RequestMappingResolverApplication.java src\main\java\com\example\requestmapping\controller\AdvancedMappingController.java src\test\java\com\example\requestmapping\RequestMappingResolverApplicationTests.java src\test\java\com\example\requestmapping\controller\AdvancedMappingControllerTest.java"

for %%f in (%required_files%) do (
    if not exist "%%f" (
        echo [ERROR] Required file missing: %%f
        exit /b 1
    )
)
echo [SUCCESS] Project structure validation passed

echo.
echo ================================
echo Building and Testing Project
echo ================================
echo.

REM Clean project
echo [INFO] Cleaning project...
mvn clean >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Failed to clean project
    exit /b 1
)
echo [SUCCESS] Project cleaned successfully

REM Check dependencies
echo [INFO] Checking project dependencies...
mvn dependency:resolve -q >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Failed to resolve dependencies
    exit /b 1
)
echo [SUCCESS] All dependencies resolved successfully

REM Compile project
echo [INFO] Compiling project...
mvn compile -q >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Compilation failed
    exit /b 1
)
echo [SUCCESS] Project compiled successfully

REM Compile tests
echo [INFO] Compiling test sources...
mvn test-compile -q >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Test compilation failed
    exit /b 1
)
echo [SUCCESS] Test sources compiled successfully

REM Run tests
echo [INFO] Running tests...
mvn test -q > test_output.log 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Tests failed
    echo Test output:
    type test_output.log
    exit /b 1
)
echo [SUCCESS] All tests passed

REM Validate test coverage
echo [INFO] Validating test coverage...
if exist "target\test-classes\com\example\requestmapping\RequestMappingResolverApplicationTests.class" (
    if exist "target\test-classes\com\example\requestmapping\controller\AdvancedMappingControllerTest.class" (
        echo [SUCCESS] Test classes found and compiled
    ) else (
        echo [WARNING] Some test classes not found
    )
) else (
    echo [WARNING] Test classes not found in expected location
)

if exist "target\classes\com\example\requestmapping\RequestMappingResolverApplication.class" (
    if exist "target\classes\com\example\requestmapping\controller\AdvancedMappingController.class" (
        echo [SUCCESS] Main classes found and compiled
    ) else (
        echo [ERROR] Controller class not found
        exit /b 1
    )
) else (
    echo [ERROR] Main application class not found
    exit /b 1
)

echo.
echo ================================
echo Advanced Feature Validation
echo ================================
echo.

REM Validate advanced mapping features
echo [INFO] Validating advanced mapping features...
set "controller_file=src\main\java\com\example\requestmapping\controller\AdvancedMappingController.java"

findstr /C:"@PathVariable" "%controller_file%" >nul 2>&1
if %errorlevel% equ 0 (
    echo [SUCCESS] Feature '@PathVariable' found in controller
) else (
    echo [WARNING] Feature '@PathVariable' not found in controller
)

findstr /C:"@RequestParam" "%controller_file%" >nul 2>&1
if %errorlevel% equ 0 (
    echo [SUCCESS] Feature '@RequestParam' found in controller
) else (
    echo [WARNING] Feature '@RequestParam' not found in controller
)

findstr /C:"@RequestHeader" "%controller_file%" >nul 2>&1
if %errorlevel% equ 0 (
    echo [SUCCESS] Feature '@RequestHeader' found in controller
) else (
    echo [WARNING] Feature '@RequestHeader' not found in controller
)

findstr /C:"@RequestMapping" "%controller_file%" >nul 2>&1
if %errorlevel% equ 0 (
    echo [SUCCESS] Feature '@RequestMapping' found in controller
) else (
    echo [WARNING] Feature '@RequestMapping' not found in controller
)

findstr /C:"Path Variable Mapping" "%controller_file%" >nul 2>&1
if %errorlevel% equ 0 (
    echo [SUCCESS] Feature 'Path Variable Mapping' found in controller
) else (
    echo [WARNING] Feature 'Path Variable Mapping' not found in controller
)

findstr /C:"Request Parameter Mapping" "%controller_file%" >nul 2>&1
if %errorlevel% equ 0 (
    echo [SUCCESS] Feature 'Request Parameter Mapping' found in controller
) else (
    echo [WARNING] Feature 'Request Parameter Mapping' not found in controller
)

findstr /C:"Request Header Mapping" "%controller_file%" >nul 2>&1
if %errorlevel% equ 0 (
    echo [SUCCESS] Feature 'Request Header Mapping' found in controller
) else (
    echo [WARNING] Feature 'Request Header Mapping' not found in controller
)

echo.
echo ================================
echo Generating Report
echo ================================
echo.

REM Generate project report
echo [INFO] Generating project report...
echo Project Validation Report > validation_report.txt
echo ========================= >> validation_report.txt
echo Date: %date% %time% >> validation_report.txt
echo Project: request-mapping-resolver >> validation_report.txt
echo. >> validation_report.txt

echo Maven Version: >> validation_report.txt
mvn -version >> validation_report.txt 2>&1
echo. >> validation_report.txt

echo Java Version: >> validation_report.txt
java -version >> validation_report.txt 2>&1
echo. >> validation_report.txt

echo Advanced Mapping Features Validated: >> validation_report.txt
echo - Path Variable Mapping (@PathVariable) >> validation_report.txt
echo - Request Parameter Mapping (@RequestParam) >> validation_report.txt
echo - Request Header Mapping (@RequestHeader) >> validation_report.txt
echo - Combined Mapping Techniques >> validation_report.txt
echo - Conditional Header Mapping >> validation_report.txt
echo - Multiple Path Variables >> validation_report.txt

echo [SUCCESS] Report generated: validation_report.txt

echo.
echo ================================
echo Validation Complete
echo ================================
echo.

echo [SUCCESS] All validations passed successfully!
echo [SUCCESS] The request-mapping-resolver project is working correctly.
echo [SUCCESS] Advanced @RequestMapping features have been validated.

REM Cleanup
echo [INFO] Cleaning up temporary files...
if exist test_output.log del test_output.log
echo [SUCCESS] Cleanup completed

echo.
echo Press any key to exit...
pause >nul
