# Playlist API - Docker Deployment Guide

## 🚀 Quick Start

### Prerequisites
- Docker Engine 20.10+
- Docker Compose 2.0+

### Start Everything
```bash
docker-compose up -d
```

This will:
1. ✅ Build PostgreSQL 16 container (playlist-postgres)
2. ✅ Build Playlist API container (playlist-api)
3. ✅ Create network bridge (playlist-network)
4. ✅ Initialize database schema + sample data
5. ✅ Expose services:
   - PostgreSQL: `localhost:5432`
   - API: `http://localhost:8081`

---

## 📊 Architecture

```
┌─────────────────────────────────────┐
│     Docker Compose Network          │
│  (playlist-network)                 │
├─────────────────────────────────────┤
│                                     │
│  ┌──────────────────┐  ┌──────────┐ │
│  │ Playlist API     │  │PostgreSQL│ │
│  │ Container        │  │16-Alpine │ │
│  ├──────────────────┤  ├──────────┤ │
│  │ Port: 8080       │  │Port:5432 │ │
│  │ (→8081 host)     │  │          │ │
│  │                  │  │playlist_ │ │
│  │ Spring Boot 3.2  │  │db        │ │
│  │ + Gemini Client  │  │          │ │
│  │ + JWT Auth       │  │VolData:  │ │
│  │ + Rate Limit     │  │postgres_ │ │
│  │                  │  │data      │ │
│  └──────────────────┘  └──────────┘ │
│         ↑              ↑             │
│         └──────────────┘             │
│      JDBC Connection                │
│                                     │
└─────────────────────────────────────┘
```

---

## 📝 Configuration

### Environment Variables (.env)

```env
# JWT Configuration
JWT_SECRET=yYEW4BRG/3DYE56KgN8Luc1x4csEMv8ZxyxPfxNWMh8BGzHTHaB0RKXDhgwLMyPt90oF0kKXDM6gLde5y9OvAg==

# AI Provider (Gemini)
AI_API_KEY=YOUR_GEMINI_API_KEY
AI_MODEL=gemini-3.1-flash-lite
AI_TIMEOUT=20

# Database (PostgreSQL in Docker)
SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/playlist_db
SPRING_DATASOURCE_USERNAME=playlist_user
SPRING_DATASOURCE_PASSWORD=playlist_secure_password_2024
SPRING_JPA_HIBERNATE_DDL_AUTO=update
```

### Docker Compose Configuration

```yaml
services:
  postgres:
    - Image: postgres:16-alpine
    - DB: playlist_db
    - User: playlist_user
    - Password: playlist_secure_password_2024
    - Volume: postgres_data (persistent)
    - Health Check: enabled
  
  playlist-api:
    - Build: Dockerfile (multi-stage)
    - Environment: .env vars
    - Port Mapping: 8080→8081
    - Depends On: postgres (health)
    - Network: playlist-network
```

---

## 🛠️ Common Commands

### Start Services
```bash
# Build + start all containers
docker-compose up -d

# View logs
docker-compose logs -f

# Rebuild API image
docker-compose up -d --build playlist-api
```

### Stop Services
```bash
# Stop all containers (keep volumes)
docker-compose down

# Stop all containers and DELETE volumes
docker-compose down -v
```

### Database Management
```bash
# Connect to PostgreSQL shell
docker exec -it playlist-postgres psql -U playlist_user -d playlist_db

# View database size
docker exec playlist-postgres psql -U playlist_user -d playlist_db -c "SELECT pg_size_pretty(pg_database_size('playlist_db'));"

# Reset database
docker-compose down -v
docker-compose up -d
```

### Monitoring
```bash
# View container status
docker-compose ps

# View all logs
docker-compose logs

# View API logs only
docker-compose logs playlist-api

# View PostgreSQL logs only
docker-compose logs postgres

# Real-time monitoring
docker stats
```

---

## 🧪 Testing Against Docker

```bash
# Test suite (19 tests)
bash test-api-curl.sh

# Extended tests (36+ cases)
bash test-api-extended.sh

# Manual test (login)
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"password123"}'
```

---

## 🔍 Health Checks

### PostgreSQL Health
```bash
docker exec playlist-postgres pg_isready -U playlist_user -d playlist_db
# Expected: accepting connections
```

### API Health
```bash
curl http://localhost:8081/actuator/health
# Expected: {"status":"UP"}
```

### Database Connection
```bash
curl -X GET http://localhost:8081/api/lists/My%20Favorite%20Songs \
  -H "Authorization: Bearer <JWT_TOKEN>"
# Should query PostgreSQL and return playlist
```

---

## 📊 Data Persistence

### Volumes
```
postgres_data/  # PostgreSQL data persists across restarts
                # Deleted only with: docker-compose down -v
```

### Initial Data
```sql
-- Automatically loaded from init-db.sql
PLAYLISTS: 1 (My Favorite Songs)
SONGS: 5 (Blinding Lights, Levitating, Do I Wanna Know?, Elephant, Good Days)
```

---

## 🚨 Troubleshooting

### API can't connect to PostgreSQL
```bash
# Check network
docker network ls
docker network inspect playlist_playlist-network

# Check PostgreSQL logs
docker-compose logs postgres

# Verify connection string
echo $SPRING_DATASOURCE_URL
# Should be: jdbc:postgresql://postgres:5432/playlist_db
```

### Port already in use
```bash
# Stop conflicting containers
docker ps
docker stop <container_id>

# Or change ports in docker-compose.yml
```

### PostgreSQL won't start
```bash
# Check volume permissions
docker-compose down -v
docker-compose up -d

# View logs
docker-compose logs postgres
```

### Slow queries
```bash
# Check PostgreSQL performance
docker exec playlist-postgres psql -U playlist_user -d playlist_db -c "EXPLAIN ANALYZE SELECT * FROM playlists;"

# View query logs
docker exec playlist-postgres tail -f /var/log/postgresql/postgresql.log
```

---

## 📦 Production Considerations

### Current Setup (Development)
- ❌ Single-node PostgreSQL
- ❌ No replication
- ❌ No backups
- ✅ Health checks enabled
- ✅ Container restart policy

### For Production
- ✅ PostgreSQL replication (Primary-Replica)
- ✅ Automated backups (WAL archiving)
- ✅ Redis for distributed caching
- ✅ Multiple API replicas (load balance with Nginx)
- ✅ Prometheus + Grafana monitoring
- ✅ ELK stack for logging
- ✅ Kubernetes orchestration

---

## 🔐 Security Notes

### Current Secrets in .env
```env
JWT_SECRET=...         # 512-bit HMAC-SHA512
AI_API_KEY=...        # Gemini API key
DB_PASSWORD=...       # PostgreSQL password
```

### For Production
- ✅ Move secrets to Docker Secrets or HashiCorp Vault
- ✅ Use IAM roles instead of credentials
- ✅ Rotate credentials regularly
- ✅ Enable PostgreSQL SSL/TLS
- ✅ Use network policies for container isolation

---

## 📚 Additional Resources

- Docker Docs: https://docs.docker.com/
- Docker Compose: https://docs.docker.com/compose/
- PostgreSQL: https://www.postgresql.org/docs/
- Spring Boot: https://spring.io/projects/spring-boot

---

**Generated:** 2026-07-22  
**Version:** 1.0  
**Status:** Production-Ready
