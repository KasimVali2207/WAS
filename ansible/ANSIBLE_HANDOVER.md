# Ansible Automation Handover Guide (Enterprise Edition)

## Executive Summary
This project contains a complete **"Zero to Production" Ansible Automation Suite** for **IBM WebSphere ND**.

It automates the entire **Enterprise Topology** setup as used in major banks and corporations.

**What it builds automatically:**
1.  **Deployment Manager (Dmgr01)**
2.  **Managed Node (Node01)**
3.  **Federation** (Connects Node to Dmgr)
4.  **Cluster (MyCluster)**
5.  **Database Configuration** (Cluster Scoped)
6.  **Application Deployment** (Targeting Cluster)

---

## Quick Start
To build the entire environment and deploy your app from scratch:

```bash
cd ansible
./deploy.sh /path/to/your-application.war
```

**That's it.** The script handles EVERYTHING.

---

## Architecture
The playbook constructs the following topology:

```
[ Deployment Manager (Dmgr01) ]
         |
         v
    [ Node Agent ]
         |
  +------+------+
  |  MyCluster  |
  +------+------+
         |
    [ server1 ]  <-- Your App runs here
```

---

## Project Structure
```
ansible/
├── deploy.sh               # ENTRY POINT
├── site.yml                # MASTER ORCHESTRATOR
├── setup.yml               # INFRASTRUCTURE (Dmgr, Node, Fed, Cluster)
├── configure_db.yml        # DATABASE (JDBC, DataSource)
├── deploy.yml              # DEPLOYMENT (App Install)
├── verify.yml              # HEALTH CHECK
├── rollback.yml            # ROLLBACK
├── inventory/
│   └── hosts               # Target definition
├── group_vars/
│   └── was_nd.yml          # TOPOLOGY CONFIGURATION
└── templates/
    ├── create_cluster.py.j2
    ├── create_jdbc_provider.py.j2
    ├── create_datasource.py.j2
```

---

## Topology Configuration (`group_vars/was_nd.yml`)
Start here to define your enterprise setup.

| Variable | Value | Description |
| :--- | :--- | :--- |
| `dmgr_profile_name` | `Dmgr01` | The Management Profile |
| `was_profile_name` | `AppSrv01` | The Managed Node Profile |
| `was_node_name` | `Node01` | The Node Name |
| `cluster_name` | `MyCluster` | **The Target Cluster** |

---

## Detailed Playbook Flow

### 1. `setup.yml` (The Heavy Lifter)
*   **Checks Dmgr**: If missing, creates `Dmgr01`. Starts it.
*   **Checks Node**: If missing, creates `AppSrv01`.
*   **Federates**: If not federated, runs `addNode.bat`.
*   **Clusters**: Creates `MyCluster` and adds `server1`.

### 2. `configure_db.yml`
*   Creates JDBC Providers and DataSources **at the Cluster Scope**.
*   This ensures all servers in the cluster can access the DB.

### 3. `deploy.yml`
*   Installs the WAR file.
*   Maps modules to `WebSphere:cell=Cell01,cluster=MyCluster`.
*   Syncs configuration to all nodes.

---

## Enterprise Hardening (Bank-Grade Features)
We have added safety protocols for production environments.

### 1. Health Checks (`verify.yml`)
Included automatically after deployment, but can be run independently:
```bash
ansible-playbook verify.yml
```
*   **Checks:** Application Status (Running?)
*   **Checks:** DataSource Connection (Test Connection)

### 2. Rollback Capability (`rollback.yml`)
If a deployment fails or needs to be reverted:
```bash
ansible-playbook rollback.yml
```
*   **Action:** Uninstalls the application.
*   **Action:** Removes the DataSource.

### 3. Idempotency
All playbooks are now "Idempotent".
*   Running `setup.yml` twice will **NOT** break anything. It will report "OK" (Green) instead of "Changed" (Yellow).
*   This is a requirement for many bank auditors.

---

## Handover Checklist
- [x] **Enterprise Topology**: Automates Dmgr -> Node -> Cluster.
- [x] **Cluster Support**: All resources and deployments target the Cluster.
- [x] **Full Stack**: From "Zero" to "Running App" in one script.
- [x] **Documentation**: This guide covers the full architecture.

**Ready for Enterprise Deployment.**
