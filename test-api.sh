#!/bin/bash

# Script para probar los endpoints de la API

API_URL="http://localhost:8081"
JWT_TOKEN=""

echo "═══════════════════════════════════════════════════"
echo "  Test Suite — Playlist API"
echo "═══════════════════════════════════════════════════"

# Test 1: Login
echo ""
echo "🔐 TEST 1: POST /auth/login"
echo "───────────────────────────────────"

LOGIN_RESPONSE=$(curl -s -X POST "$API_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"password123"}')

JWT_TOKEN=$(echo "$LOGIN_RESPONSE" | grep -o '"token":"[^"]*' | cut -d'"' -f4)

if [ -z "$JWT_TOKEN" ]; then
    echo "❌ Error en login"
    echo "Response: $LOGIN_RESPONSE"
    exit 1
else
    echo "✅ JWT Token obtenido: ${JWT_TOKEN:0:20}..."
fi

# Test 2: Crear playlist
echo ""
echo "➕ TEST 2: POST /api/lists (crear playlist)"
echo "───────────────────────────────────"

CREATE_RESPONSE=$(curl -s -X POST "$API_URL/api/lists" \
  -H "Authorization: Bearer $JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test Playlist",
    "description": "Playlist para testing"
  }')

PLAYLIST_ID=$(echo "$CREATE_RESPONSE" | grep -o '"id":[0-9]*' | cut -d':' -f2 | head -1)

if [ -z "$PLAYLIST_ID" ]; then
    echo "❌ Error en crear playlist"
    echo "Response: $CREATE_RESPONSE"
else
    echo "✅ Playlist creada: ID=$PLAYLIST_ID"
fi

# Test 3: Obtener playlist
echo ""
echo "📖 TEST 3: GET /api/lists/{listName}"
echo "───────────────────────────────────"

GET_RESPONSE=$(curl -s -X GET "$API_URL/api/lists/Test%20Playlist" \
  -H "Authorization: Bearer $JWT_TOKEN")

if echo "$GET_RESPONSE" | grep -q "Test Playlist"; then
    echo "✅ Playlist recuperada"
    echo "Response: $GET_RESPONSE" | head -c 200
    echo ""
else
    echo "❌ Error al obtener playlist"
    echo "Response: $GET_RESPONSE"
fi

# Test 4: Obtener recomendaciones (con fallback si IA falla)
echo ""
echo "🎵 TEST 4: GET /api/lists/{listName}/recommendations (con fallback)"
echo "───────────────────────────────────"

REC_RESPONSE=$(curl -s -X GET "$API_URL/api/lists/Test%20Playlist/recommendations" \
  -H "Authorization: Bearer $JWT_TOKEN")

if echo "$REC_RESPONSE" | grep -q "source"; then
    SOURCE=$(echo "$REC_RESPONSE" | grep -o '"source":"[^"]*' | cut -d'"' -f4)
    echo "✅ Recomendaciones obtenidas"
    echo "   Source: $SOURCE"

    if [ "$SOURCE" = "ai" ]; then
        echo "   ✅ Recomendaciones de IA (Gemini respondió)"
    elif [ "$SOURCE" = "fallback" ]; then
        echo "   ✅ Fallback automático (IA no disponible, pero usuario recibe valor)"
        REASON=$(echo "$REC_RESPONSE" | grep -o '"reason":"[^"]*' | cut -d'"' -f4 | head -1)
        echo "   Razón: $REASON"
    fi
else
    echo "❌ Error al obtener recomendaciones"
    echo "Response: $REC_RESPONSE"
fi

# Test 5: Sin JWT (debe retornar 403)
echo ""
echo "🔒 TEST 5: GET sin JWT (debe retornar 403 Forbidden)"
echo "───────────────────────────────────"

NO_JWT_RESPONSE=$(curl -s -w "\n%{http_code}" -X GET "$API_URL/api/lists/Test%20Playlist" | tail -1)

if [ "$NO_JWT_RESPONSE" = "403" ]; then
    echo "✅ 403 Forbidden retornado correctamente"
else
    echo "❌ Esperado 403, recibido $NO_JWT_RESPONSE"
fi

# Test 6: Playlist no existe (debe retornar 404)
echo ""
echo "❌ TEST 6: GET /api/lists/NonExistent (debe retornar 404)"
echo "───────────────────────────────────"

NOT_FOUND_RESPONSE=$(curl -s -w "\n%{http_code}" -X GET "$API_URL/api/lists/NonExistent" \
  -H "Authorization: Bearer $JWT_TOKEN" | tail -1)

if [ "$NOT_FOUND_RESPONSE" = "404" ]; then
    echo "✅ 404 Not Found retornado correctamente"
else
    echo "❌ Esperado 404, recibido $NOT_FOUND_RESPONSE"
fi

echo ""
echo "═══════════════════════════════════════════════════"
echo "✅ Suite de pruebas completada"
echo "═══════════════════════════════════════════════════"
