# WebSphere ND Deployment Automation

Automated deployment of WAR files to IBM WebSphere Application Server Network Deployment using Ansible.

## Goal

**Simple workflow:** Developer gives you a WAR file -> You run ONE command -> Application automatically deploys to WebSphere ND

## Quick Start

### Deploy Any WAR File

```bash
cd ansible
./deploy.sh /path/to/your-application.war
```

That's it! The script will:
- Validate the WAR file
- Extract application name automatically
- Configure WebSphere Infrastructure (Dmgr/Node/Cluster)
- Configure Database Connectivity (JDBC/DataSource)
- Deploy to WebSphere ND
- Verify deployment
- Show you the application URL

### Examples

```bash
# Deploy with auto-detected name
./deploy.sh ../target/employee-management.war

# Deploy with custom app name or parameters by editing the script or passing env vars
```

## Prerequisites

1.  **WebSphere ND**: Installed and Running (Dmgr, Node Agent).
2.  **Ansible**: Installed locally (WSL/Linux).
3.  **Maven**: Installed (if building from source).

## What Happens During Deployment

1. **Validates** WAR file exists
2. **Setup Infrastructure**: Creates Dmgr, Node, Federation, Cluster
3. **Setup Database**: Creates Cluster-scoped JDBC Provider and DataSource
4. **Deploy Application**: Installs WAR mapped to Cluster
5. **Verify**: Ensures application is running

## Access Your Application

After deployment:
- **Application:** http://localhost:9080/your-app-name
- **Admin Console:** http://localhost:9060/ibm/console

## Project Structure

```
employee-management-system/
├── ansible/
│   ├── deploy.sh           # Main Deployment Script
│   ├── ANSIBLE_HANDOVER.md # Detailed Guide
│   ├── site.yml            # Master Playbook
│   ├── group_vars/         # Configuration
│   └── templates/          # Jython Templates
├── src/                    # Java Source
└── pom.xml                 # Maven Config
```
