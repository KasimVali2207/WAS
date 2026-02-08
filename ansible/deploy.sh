#!/bin/bash

# ==============================================================================
# WebSphere ND "Zero to Production" Deployment Script
# ==============================================================================

# Colors
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

echo -e "${BLUE}WebSphere ND - Enterprise Deployment Wizard${NC}"
echo

# ------------------------------------------------------------------------------
# 1. WAR File Selection
# ------------------------------------------------------------------------------
WAR_FILE="$1"

if [ -z "$WAR_FILE" ]; then
    echo -e "${YELLOW}Deploying Application...${NC}"
    read -p "Enter path to WAR file (e.g., /mnt/c/Apps/myapp.war): " WAR_FILE
fi

# Verify WAR file
if [ ! -f "$WAR_FILE" ]; then
    echo -e "${RED}Error: File not found at $WAR_FILE${NC}"
    exit 1
fi

echo -e "${GREEN}WAR File selected: $WAR_FILE${NC}"
echo

# ------------------------------------------------------------------------------
# 2. Database Configuration
# ------------------------------------------------------------------------------
echo -e "${YELLOW}Database Configuration${NC}"
echo "1) PostgreSQL"
echo "2) Oracle"
echo "3) H2 / None (Embedded)"
read -p "Select Database Type [1-3]: " DB_CHOICE

DB_VARS=""

if [ "$DB_CHOICE" == "1" ]; then
    DB_TYPE="postgresql"
    echo -e "\n${BLUE}--- PostgreSQL Setup ---${NC}"
    read -p "DB Host [localhost]: " DB_HOST
    DB_HOST=${DB_HOST:-localhost}
    
    read -p "DB Port [5432]: " DB_PORT
    DB_PORT=${DB_PORT:-5432}
    
    read -p "Database Name: " DB_NAME
    read -p "DB User: " DB_USER
    read -s -p "DB Password: " DB_PASSWORD
    echo
    
    read -p "Path to JDBC Driver JAR (e.g., /mnt/c/Drivers/postgresql.jar): " JDBC_DRIVER
    
    DB_VARS="-e db_type=$DB_TYPE -e db_host=$DB_HOST -e db_port=$DB_PORT -e db_name=$DB_NAME -e db_user=$DB_USER -e db_password=$DB_PASSWORD -e jdbc_driver_path=$JDBC_DRIVER"

elif [ "$DB_CHOICE" == "2" ]; then
    DB_TYPE="oracle"
    echo -e "\n${BLUE}--- Oracle Setup ---${NC}"
    read -p "Oracle JDBC URL (e.g., jdbc:oracle:thin:@host:1521:ORCL): " DB_URL
    read -p "DB User: " DB_USER
    read -s -p "DB Password: " DB_PASSWORD
    echo
    
    read -p "Path to ojdbc8.jar (e.g., /mnt/c/Drivers/ojdbc8.jar): " JDBC_DRIVER
    
    DB_VARS="-e db_type=$DB_TYPE -e db_url=$DB_URL -e db_user=$DB_USER -e db_password=$DB_PASSWORD -e jdbc_driver_path=$JDBC_DRIVER"

else
    DB_TYPE="h2"
    echo -e "\n${GREEN}Using Embedded/No Database.${NC}"
    DB_VARS="-e db_type=$DB_TYPE"
fi

echo

# ------------------------------------------------------------------------------
# 3. Execution
# ------------------------------------------------------------------------------

# Normalize App Name from WAR file
APP_NAME=$(basename "$WAR_FILE" .war)
CONTEXT_ROOT="/$APP_NAME"

echo -e "${BLUE}Starting Deployment for '$APP_NAME'...${NC}"
echo -e "(This will configure Profiles, Fedora, Cluster, DB, and App)"
echo

# Run Ansible
echo
echo -e "${BLUE}Executing Ansible Playbook...${NC}"
echo

ansible-playbook site.yml \
    -e "war_file='$WAR_FILE'" \
    -e "app_name='$APP_NAME'" \
    -e "target_app_name='$APP_NAME'" \
    -e "context_root='$CONTEXT_ROOT'" \
    -e "db_type='$DB_TYPE'" \
    -e "db_host='${DB_HOST:-}'" \
    -e "db_port='${DB_PORT:-}'" \
    -e "db_name='${DB_NAME:-}'" \
    -e "db_user='${DB_USER:-}'" \
    -e "db_password='${DB_PASSWORD:-}'" \
    -e "db_url='${DB_URL:-}'" \
    -e "jdbc_driver_path='${JDBC_DRIVER:-}'"

if [ $? -eq 0 ]; then
    echo
    echo -e "${GREEN}DEPLOYMENT SUCCESSFUL!${NC}"
    echo -e "Application is running on the Cluster."
else
    echo
    echo -e "${RED}DEPLOYMENT FAILED.${NC}"
    exit 1
fi
