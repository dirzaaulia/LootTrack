#!/usr/bin/env bash
# ==============================================================================
# LootTrack Production Deployment Script for Oracle Cloud VM
# ==============================================================================
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd "${SCRIPT_DIR}/.." && pwd)"

cd "${ROOT_DIR}"

echo "========================================================"
echo " Starting LootTrack Production Deployment on Oracle VM  "
echo "========================================================"

# 1. Prerequisite checks
command -v docker >/dev/null 2>&1 || { echo "[ERROR] Docker is not installed."; exit 1; }
docker compose version >/dev/null 2>&1 || { echo "[ERROR] Docker Compose plugin is not installed."; exit 1; }

# 2. Check configuration and secrets
if [ ! -f "backend/.env" ]; then
    echo "[ERROR] Missing backend/.env file."
    echo "        Copy backend/.env.example to backend/.env and populate credentials."
    exit 1
fi

mkdir -p secrets
chmod 700 secrets

if [ ! -f "secrets/pg_password.txt" ]; then
    echo "[ERROR] Missing secrets/pg_password.txt."
    echo "        Generate a strong password: openssl rand -base64 32 > secrets/pg_password.txt"
    exit 1
fi

if [ ! -f "secrets/firebase_credentials.json" ]; then
    echo "[ERROR] Missing secrets/firebase_credentials.json (Firebase Service Account JSON)."
    exit 1
fi

if [ ! -f "secrets/steam_api_key.txt" ]; then
    echo "[WARN] secrets/steam_api_key.txt not found. Creating empty placeholder."
    touch secrets/steam_api_key.txt
fi

chmod 600 secrets/*

# 3. Build & Deploy Containers
echo "[INFO] Building LootTrack backend container..."
docker compose build --pull

echo "[INFO] Starting isolated PostgreSQL database..."
docker compose up -d loottrack-postgres

echo "[INFO] Waiting for database healthcheck to pass..."
until docker compose exec -T loottrack-postgres pg_isready -U loottrack -d loottrack >/dev/null 2>&1; do
    echo "       Waiting for PostgreSQL to accept connections..."
    sleep 2
done
echo "[SUCCESS] Database is healthy and isolated."

echo "[INFO] Starting LootTrack backend service..."
docker compose up -d loottrack-backend

echo "[INFO] Verifying backend healthz endpoint..."
sleep 5
for i in {1..10}; do
    if curl -s -f http://127.0.0.1:8088/healthz >/dev/null 2>&1; then
        echo "[SUCCESS] LootTrack backend is live and healthy on port 8088!"
        curl -s http://127.0.0.1:8088/healthz
        echo ""
        break
    fi
    echo "       Waiting for service ready (attempt $i/10)..."
    sleep 3
done

echo ""
echo "========================================================"
echo " Deployment Complete! Service status:"
echo "========================================================"
docker compose ps
