.PHONY: help build run stop logs test clean

help:
	@echo "╔════════════════════════════════════════╗"
	@echo "║   Playlist API — Docker Commands       ║"
	@echo "╚════════════════════════════════════════╝"
	@echo ""
	@echo "Comandos disponibles:"
	@echo ""
	@echo "  make build      → Buildear imagen Docker"
	@echo "  make run        → Lanzar API en contenedor"
	@echo "  make stop       → Detener contenedor"
	@echo "  make logs       → Ver logs en vivo"
	@echo "  make test       → Correr suite de tests"
	@echo "  make restart    → Reiniciar API"
	@echo "  make clean      → Limpiar (detener + remover imagen)"
	@echo ""

build:
	@echo "📦 Buildando imagen Docker..."
	docker build -t playlist-api:1.0.0 .
	@echo "✅ Build completado"

run:
	@echo "🚀 Lanzando API en puerto 8080..."
	@if [ -f .env ]; then \
		export $$(cat .env | xargs); \
		docker run -d --name playlist-api -p 8080:8080 \
			-e AI_API_KEY="$${AI_API_KEY}" \
			-e JWT_SECRET="$${JWT_SECRET}" \
			-e AI_TIMEOUT=10 \
			playlist-api:1.0.0; \
		echo "✅ API lanzada en http://localhost:8080"; \
		sleep 3; \
		make logs; \
	else \
		echo "❌ Falta archivo .env"; \
		exit 1; \
	fi

stop:
	@echo "⛔ Deteniendo API..."
	@docker stop playlist-api 2>/dev/null || echo "API no está corriendo"
	@echo "✅ API detenida"

logs:
	@docker logs -f playlist-api

test:
	@echo "🧪 Corriendo tests..."
	@chmod +x test-api.sh
	@./test-api.sh

restart: stop
	@sleep 2
	@make run

clean: stop
	@echo "🧹 Limpiando..."
	@docker rm playlist-api 2>/dev/null || echo "Contenedor no existe"
	@docker rmi playlist-api:1.0.0 2>/dev/null || echo "Imagen no existe"
	@echo "✅ Limpieza completada"

ps:
	@echo "Contenedores corriendo:"
	@docker ps -a | grep playlist-api || echo "No hay contenedor de playlist-api"
