#!/bin/bash

# Verificar estado de la API

API_URL="http://localhost:8081"
MAX_RETRIES=30
RETRY_COUNT=0

echo "🔍 Verificando disponibilidad de la API..."

while [ $RETRY_COUNT -lt $MAX_RETRIES ]; do
    RESPONSE=$(curl -s -o /dev/null -w "%{http_code}" "$API_URL/actuator/health" 2>/dev/null)

    if [ "$RESPONSE" = "200" ]; then
        echo "✅ API LISTA en $API_URL"
        echo ""
        echo "JWT_SECRET: $(grep JWT_SECRET .env | cut -d'=' -f2)"
        echo ""
        echo "Endpoints:"
        echo "  📝 POST   /auth/login"
        echo "  📖 GET    /api/lists/{listName}"
        echo "  ➕ POST   /api/lists"
        echo "  🎵 GET    /api/lists/{listName}/recommendations (con fallback)"
        echo ""
        exit 0
    fi

    RETRY_COUNT=$((RETRY_COUNT + 1))
    if [ $((RETRY_COUNT % 3)) -eq 0 ]; then
        echo "⏳ Intento $RETRY_COUNT/$MAX_RETRIES... (esperando build)"
    fi
    sleep 2
done

echo "❌ Timeout esperando API (check logs: docker logs playlist-api)"
exit 1
