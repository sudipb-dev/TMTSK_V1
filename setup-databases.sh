#!/bin/bash
# TMTSK Microservices Database Setup Script for PostgreSQL 13+ (Linux/Mac)

echo "=========================================="
echo "TMTSK Microservices PostgreSQL Setup"
echo "=========================================="
echo ""

# Check if psql is installed
if ! command -v psql &> /dev/null; then
    echo "PostgreSQL client (psql) is not installed. Please install PostgreSQL."
    exit 1
fi

echo "Enter PostgreSQL superuser (default: postgres):"
read -p "Username [postgres]: " db_user
db_user=${db_user:-postgres}

echo "Enter PostgreSQL password:"
read -s db_password

echo ""
echo "Creating databases..."

# Function to execute SQL
execute_sql() {
    PGPASSWORD="$db_password" psql -U "$db_user" -h localhost -p 5432 -c "$1"
}

# Create Login Database
echo "Creating tmtsk_login_db..."
execute_sql "CREATE DATABASE tmtsk_login_db ENCODING 'UTF8' LC_COLLATE 'C' LC_CTYPE 'C';"

# Create Master Database
echo "Creating tmtsk_master_db..."
execute_sql "CREATE DATABASE tmtsk_master_db ENCODING 'UTF8' LC_COLLATE 'C' LC_CTYPE 'C';"

# Create Admin Database
echo "Creating tmtsk_admin_db..."
execute_sql "CREATE DATABASE tmtsk_admin_db ENCODING 'UTF8' LC_COLLATE 'C' LC_CTYPE 'C';"

# Create application user
echo "Creating application user (tmtsk_user)..."
execute_sql "CREATE USER tmtsk_user WITH PASSWORD 'tmtsk_password';"

# Grant privileges
echo "Granting privileges..."
execute_sql "GRANT ALL PRIVILEGES ON DATABASE tmtsk_login_db TO tmtsk_user;"
execute_sql "GRANT ALL PRIVILEGES ON DATABASE tmtsk_master_db TO tmtsk_user;"
execute_sql "GRANT ALL PRIVILEGES ON DATABASE tmtsk_admin_db TO tmtsk_user;"

echo ""
echo "=========================================="
echo "Database Setup Completed!"
echo "=========================================="
echo ""
echo "Created databases:"
echo "  - tmtsk_login_db"
echo "  - tmtsk_master_db"
echo "  - tmtsk_admin_db"
echo ""
echo "Created user:"
echo "  - tmtsk_user (password: tmtsk_password)"
echo ""
echo "Connection details for application.yml:"
echo "  url: jdbc:postgresql://localhost:5432/database_name"
echo "  username: tmtsk_user"
echo "  password: tmtsk_password"
echo "  driver-class-name: org.postgresql.Driver"
echo ""
