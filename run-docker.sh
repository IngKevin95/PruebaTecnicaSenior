#!/bin/bash

# Script para dockerizar y lanzar la API

set -e

echo "═══════════════════════════════════════════════════"
echo "  Playlist API — Docker Build & Run"
echo "═══════════════════════════════════════════════════"

# Verificar .env
if [ ! -f .env ]; then
    echo "❌ Falta archivo .env"
    echo "✅ Copia .env.example a .env y configura las variables:"
    echo "   - AI_API_KEY (tu API key de Gemini)"
    echo "   - JWT_SECRET (secreto para JWT tokens)"
    exit 1
fi

# Cargar variables desde .env
export $(cat .env | xargs)

# Build image
echo "📦 Buildando imagen Docker..."
docker build -t playlist-api:1.0.0 .

# Lanzar container
echo "🚀 Lanzando API en puerto 8080..."
docker run -d \
    --name playlist-api \
    -p 8080:8080 \
    -e AI_API_KEY="${AI_API_KEY}" \
    -e JWT_SECRET="${JWT_SECRET}" \
    -e AI_TIMEOUT=10 \
    playlist-api:1.0.0

# Esperar a que la API esté lista
echo "⏳ Esperando a que la API inicie..."
sleep 5

# Verificar health
HEALTH_CHECK=$(curl -s http://localhost:8080/actuator/health || echo '{"status":"DOWN"}')

if echo "$HEALTH_CHECK" | grep -q "UP"; then
    echo "✅ API está lista en http://localhost:8080"
    echo ""
    echo "Endpoints disponibles:"
    echo "  POST   /auth/login              → Generar JWT token"
    echo "  GET    /api/lists/{listName}    → Obtener playlist"
    echo "  POST   /api/lists               → Crear playlist"
    echo "  GET    /api/lists/{listName}/recommendations → Obtener recomendaciones (con fallback)"
    echo ""
    echo "Docker:"
    echo "  Ver logs:     docker logs -f playlist-api"
    echo "  Detener:      docker stop playlist-api"
    echo "  Remover:      docker rm playlist-api"
else
    echo "❌ API no respondió correctamente"
    echo "   Revisa logs: docker logs playlist-api"
    exit 1
fi
