@echo off
REM TMTSK Microservices PostgreSQL 13 Setup Script for Windows

echo ==========================================
echo TMTSK Microservices PostgreSQL Setup
echo ==========================================
echo.

REM Set PostgreSQL connection details
set PGHOST=localhost
set PGPORT=5432
set PGUSER=postgres

REM Prompt for password
set /p PGPASSWORD="Enter PostgreSQL password: "

REM Check if psql is accessible
psql -U %PGUSER% -h %PGHOST% -p %PGPORT% -c "SELECT 1;" > nul 2>&1
if errorlevel 1 (
    echo Error: Cannot connect to PostgreSQL. Ensure PostgreSQL is running and password is correct.
    pause
    exit /b 1
)

echo.
echo Creating databases...

REM Create Login Database
echo Creating tmtsk_login_db...
psql -U %PGUSER% -h %PGHOST% -p %PGPORT% -c "CREATE DATABASE tmtsk_login_db ENCODING 'UTF8' LC_COLLATE 'C' LC_CTYPE 'C';" 2>nul

REM Create Master Database
echo Creating tmtsk_master_db...
psql -U %PGUSER% -h %PGHOST% -p %PGPORT% -c "CREATE DATABASE tmtsk_master_db ENCODING 'UTF8' LC_COLLATE 'C' LC_CTYPE 'C';" 2>nul

REM Create Admin Database
echo Creating tmtsk_admin_db...
psql -U %PGUSER% -h %PGHOST% -p %PGPORT% -c "CREATE DATABASE tmtsk_admin_db ENCODING 'UTF8' LC_COLLATE 'C' LC_CTYPE 'C';" 2>nul

REM Create application user
echo Creating application user (tmtsk_user)...
psql -U %PGUSER% -h %PGHOST% -p %PGPORT% -c "CREATE USER tmtsk_user WITH PASSWORD 'tmtsk_password';" 2>nul

REM Grant privileges on login database
echo Granting privileges...
psql -U %PGUSER% -h %PGHOST% -p %PGPORT% -d tmtsk_login_db -c "GRANT ALL PRIVILEGES ON SCHEMA public TO tmtsk_user;"
psql -U %PGUSER% -h %PGHOST% -p %PGPORT% -d tmtsk_login_db -c "ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON TABLES TO tmtsk_user;"
psql -U %PGUSER% -h %PGHOST% -p %PGPORT% -d tmtsk_login_db -c "ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON SEQUENCES TO tmtsk_user;"

REM Grant privileges on master database
psql -U %PGUSER% -h %PGHOST% -p %PGPORT% -d tmtsk_master_db -c "GRANT ALL PRIVILEGES ON SCHEMA public TO tmtsk_user;"
psql -U %PGUSER% -h %PGHOST% -p %PGPORT% -d tmtsk_master_db -c "ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON TABLES TO tmtsk_user;"
psql -U %PGUSER% -h %PGHOST% -p %PGPORT% -d tmtsk_master_db -c "ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON SEQUENCES TO tmtsk_user;"

REM Grant privileges on admin database
psql -U %PGUSER% -h %PGHOST% -p %PGPORT% -d tmtsk_admin_db -c "GRANT ALL PRIVILEGES ON SCHEMA public TO tmtsk_user;"
psql -U %PGUSER% -h %PGHOST% -p %PGPORT% -d tmtsk_admin_db -c "ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON TABLES TO tmtsk_user;"
psql -U %PGUSER% -h %PGHOST% -p %PGPORT% -d tmtsk_admin_db -c "ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON SEQUENCES TO tmtsk_user;"

echo.
echo ==========================================
echo Database Setup Completed!
echo ==========================================
echo.
echo Created databases:
echo   - tmtsk_login_db
echo   - tmtsk_master_db
echo   - tmtsk_admin_db
echo.
echo Created user:
echo   - tmtsk_user (password: tmtsk_password)
echo.
echo Connection details for application.yml:
echo   url: jdbc:postgresql://localhost:5432/database_name
echo   username: tmtsk_user
echo   password: tmtsk_password
echo   driver-class-name: org.postgresql.Driver
echo.
pause
