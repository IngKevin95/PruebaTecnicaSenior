# Docker — Playlist API

Guía para dockerizar y lanzar la API en contenedor.

## Requisitos

- Docker 20.10+
- Docker Compose 2.0+ (opcional)

## Quick Start

### 1. Configurar variables de entorno

```bash
cp .env.example .env
# Editar .env y agregar:
# - AI_API_KEY=tu_api_key_de_gemini
# - JWT_SECRET=tu_secreto_jwt
```

### 2. Buildear imagen

```bash
docker build -t playlist-api:1.0.0 .
```

O con make:
```bash
make build
```

### 3. Lanzar contenedor

```bash
docker run -d \
  --name playlist-api \
  -p 8080:8080 \
  -e AI_API_KEY="${AI_API_KEY}" \
  -e JWT_SECRET="${JWT_SECRET}" \
  -e AI_TIMEOUT=10 \
  playlist-api:1.0.0
```

O con make:
```bash
make run
```

### 4. Verificar que la API está lista

```bash
curl http://localhost:8080/actuator/health
# Response: {"status":"UP"}
```

### 5. Probar endpoints

```bash
make test
```

O manualmente:
```bash
chmod +x test-api.sh
./test-api.sh
```

---

## Comandos Make

| Comando | Descripción |
|---------|------------|
| `make help` | Ver todos los comandos |
| `make build` | Buildear imagen Docker |
| `make run` | Lanzar API en puerto 8080 |
| `make stop` | Detener contenedor |
| `make logs` | Ver logs en vivo |
| `make test` | Correr suite de tests |
| `make restart` | Reiniciar API |
| `make clean` | Detener + remover imagen |
| `make ps` | Ver estado del contenedor |

---

## Docker Compose

Alternativa simplificada usando docker-compose:

```bash
# Lanzar
docker-compose up -d

# Ver logs
docker-compose logs -f

# Detener
docker-compose down

# Limpiar todo
docker-compose down -v
```

---

## Estructura de la imagen Docker

**Multi-stage build:**
1. **Builder stage**: Compila el JAR con Maven en Java 17
2. **Runtime stage**: JRE Alpine (imagen pequeña) para ejecutar JAR

**Tamaño final:** ~300MB (optimizado)

---

## Endpoints disponibles

| Método | Endpoint | Descripción | Auth |
|--------|----------|-------------|------|
| `POST` | `/auth/login` | Generar JWT token | ❌ No |
| `GET` | `/api/lists/{listName}` | Obtener playlist | ✅ JWT |
| `POST` | `/api/lists` | Crear playlist | ✅ JWT |
| `DELETE` | `/api/lists/{listName}` | Eliminar playlist | ✅ JWT |
| `GET` | `/api/lists/{listName}/recommendations` | Obtener recomendaciones (con fallback) | ✅ JWT |

---

## Troubleshooting

### API no responde
```bash
# Ver logs
docker logs playlist-api

# Reiniciar
make restart
```

### Puerto 8080 en uso
```bash
# Cambiar puerto en docker run
docker run -p 8081:8080 playlist-api:1.0.0

# O detener lo que use el puerto
lsof -i :8080  # Linux/Mac
netstat -ano | findstr :8080  # Windows
```

### Variables de entorno no inyectadas
```bash
# Verificar que .env existe
cat .env

# Verificar que docker recibió las variables
docker inspect playlist-api | grep -A 20 "Env"
```

### Gemini API no disponible → Fallback automático
La API está diseñada para fallar gracefully:
- Si Gemini falla (timeout, API key inválida, rate limit)
- El endpoint retorna HTTP 200 con fallback genérico
- Usuario recibe 5 canciones estándar (no error)

```bash
# Verificar fallback en logs
docker logs playlist-api | grep "fallback"
```

---

## Production Checklist

- [ ] API key de Gemini configurada en .env
- [ ] JWT_SECRET es un valor aleatorio fuerte (no "secret")
- [ ] Health check configurado: `curl http://localhost:8080/actuator/health`
- [ ] Rate limiting activo (10 req/min por cliente)
- [ ] Caché habilitado (TTL 1h)
- [ ] Logs monitoreados: `docker logs -f playlist-api`

---

## Referencia

- [Spring Boot Docker](https://spring.io/guides/gs/spring-boot-docker/)
- [Docker Best Practices](https://docs.docker.com/develop/dev-best-practices/)
- [Docker Compose](https://docs.docker.com/compose/)
