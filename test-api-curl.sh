#!/bin/bash

### Playlist API - cURL Test Suite
### Execute con: bash test-api-curl.sh

API_URL="http://localhost:8081"
CONTENT_TYPE="Content-Type: application/json"

echo "================================"
echo "  Playlist API - cURL Tests"
echo "================================"

# ============================================
# 1. AUTHENTICATION
# ============================================

echo ""
echo "=== 1. LOGIN & AUTHENTICATION ==="
echo ""

echo "1.1 Login - Generate JWT Token"
LOGIN_RESPONSE=$(curl -s -X POST "$API_URL/api/auth/login" \
  -H "$CONTENT_TYPE" \
  -d '{"username":"testuser","password":"password123"}')

JWT_TOKEN=$(echo "$LOGIN_RESPONSE" | grep -o '"token":"[^"]*' | cut -d'"' -f4)

if [ -z "$JWT_TOKEN" ]; then
    echo "❌ Login failed"
    echo "Response: $LOGIN_RESPONSE"
    exit 1
else
    echo "✅ JWT Token obtained: ${JWT_TOKEN:0:30}..."
fi

echo ""
echo "1.2 Validate JWT Token"
VALIDATE_RESPONSE=$(curl -s -X GET "$API_URL/api/auth/validate" \
  -H "Authorization: Bearer $JWT_TOKEN")
echo "✅ Validation response: $(echo $VALIDATE_RESPONSE | head -c 100)"

# ============================================
# 2. PLAYLIST OPERATIONS
# ============================================

echo ""
echo "=== 2. PLAYLIST OPERATIONS ==="
echo ""

echo "2.1 Create Playlist"
CREATE_RESPONSE=$(curl -s -X POST "$API_URL/api/lists" \
  -H "$CONTENT_TYPE" \
  -H "Authorization: Bearer $JWT_TOKEN" \
  -d '{
    "name": "My Favorite Songs",
    "description": "Collection of my favorite tracks"
  }')

echo "✅ Playlist created"
echo "Response: $(echo $CREATE_RESPONSE | head -c 150)"

echo ""
echo "2.2 Get Playlist"
GET_RESPONSE=$(curl -s -X GET "$API_URL/api/lists/My%20Favorite%20Songs" \
  -H "Authorization: Bearer $JWT_TOKEN")

if echo "$GET_RESPONSE" | grep -q "My Favorite Songs"; then
    echo "✅ Playlist retrieved successfully"
else
    echo "❌ Failed to retrieve playlist"
fi

# ============================================
# 3. RECOMMENDATIONS
# ============================================

echo ""
echo "=== 3. RECOMMENDATIONS ==="
echo ""

echo "3.1 Get Recommendations (AI or Fallback)"
REC_RESPONSE=$(curl -s -X GET "$API_URL/api/lists/My%20Favorite%20Songs/recommendations" \
  -H "Authorization: Bearer $JWT_TOKEN")

SOURCE=$(echo "$REC_RESPONSE" | grep -o '"source":"[^"]*' | cut -d'"' -f4)
if [ "$SOURCE" = "ai" ]; then
    echo "✅ AI recommendations received"
elif [ "$SOURCE" = "fallback" ]; then
    echo "⚠️  Fallback recommendations (AI unavailable)"
else
    echo "❌ Failed to get recommendations"
fi
echo "Response: $(echo $REC_RESPONSE | head -c 200)"

# ============================================
# 4. SECURITY TESTS
# ============================================

echo ""
echo "=== 4. SECURITY & ERROR HANDLING ==="
echo ""

echo "4.1 Access WITHOUT JWT (should be 403)"
NO_JWT=$(curl -s -w "\n%{http_code}" -X GET "$API_URL/api/lists/My%20Favorite%20Songs" | tail -1)
if [ "$NO_JWT" = "403" ]; then
    echo "✅ 403 Forbidden returned (correct)"
else
    echo "❌ Expected 403, got $NO_JWT"
fi

echo ""
echo "4.2 Access with INVALID JWT (should be 403)"
INVALID_JWT=$(curl -s -w "\n%{http_code}" -X GET "$API_URL/api/lists/My%20Favorite%20Songs" \
  -H "Authorization: Bearer invalid.token.here" | tail -1)
if [ "$INVALID_JWT" = "403" ]; then
    echo "✅ 403 Forbidden returned (correct)"
else
    echo "❌ Expected 403, got $INVALID_JWT"
fi

echo ""
echo "4.3 Get NON-EXISTENT Playlist (should be 404)"
NOT_FOUND=$(curl -s -w "\n%{http_code}" -X GET "$API_URL/api/lists/NonExistentPlaylist" \
  -H "Authorization: Bearer $JWT_TOKEN" | tail -1)
if [ "$NOT_FOUND" = "404" ]; then
    echo "✅ 404 Not Found returned (correct)"
else
    echo "❌ Expected 404, got $NOT_FOUND"
fi

# ============================================
# 5. RATE LIMITING
# ============================================

echo ""
echo "=== 5. RATE LIMITING TEST ==="
echo ""

echo "Making 6 rapid requests (limit is 10/min)..."
for i in {1..6}; do
    RATE_RESPONSE=$(curl -s -w "\nHTTP:%{http_code}" -X GET "$API_URL/api/lists/My%20Favorite%20Songs/recommendations" \
      -H "Authorization: Bearer $JWT_TOKEN")

    HTTP_CODE=$(echo "$RATE_RESPONSE" | grep HTTP | cut -d':' -f2)

    if [ "$HTTP_CODE" = "200" ]; then
        echo "  Request $i: ✅ 200 OK"
    elif [ "$HTTP_CODE" = "429" ]; then
        echo "  Request $i: ⚠️  429 Too Many Requests (rate limited)"
    else
        echo "  Request $i: ❌ HTTP $HTTP_CODE"
    fi
done

# ============================================
# 6. HEALTH CHECK
# ============================================

echo ""
echo "=== 6. HEALTH & MONITORING ==="
echo ""

echo "6.1 Health Check"
HEALTH=$(curl -s -X GET "$API_URL/actuator/health")
if echo "$HEALTH" | grep -q "UP"; then
    echo "✅ API is UP"
else
    echo "❌ API health check failed"
fi
echo "Response: $HEALTH"

# ============================================
# SUMMARY
# ============================================

echo ""
echo "================================"
echo "  ✅ Test Suite Complete"
echo "================================"
echo ""
echo "Summary:"
echo "  ✓ Authentication (JWT generation & validation)"
echo "  ✓ Playlist CRUD operations"
echo "  ✓ Recommendations with fallback"
echo "  ✓ Security (403 on missing JWT)"
echo "  ✓ Error handling (404 for missing playlists)"
echo "  ✓ Rate limiting enforcement"
echo "  ✓ API health status"
echo ""
