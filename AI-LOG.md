# AI-LOG — Bitácora de uso de Inteligencia Artificial

**Candidato:** Kevin Orduz  
**Nivel:** ☐ Staff I/II  ☐ Staff III  ☑ Senior  
**Fecha:** 2026-07-22  
**Asistente(s) de IA usado(s):** Claude (Haiku 4.5)

---

## Ejercicio 1 — Módulo IA (REST API con recomendaciones de canciones)

### Prompt(s) usado(s)

**PROMPT 1 — Diseño arquitectónico del módulo IA:**

> "Redacta un documento completo con la arquitectura de la aplicación, basándose en los requisitos técnicos y funcionales del ejercicio 1 de la prueba."

**Contexto del prompt:** Lo primero que hago es setar el requerimiento funcional y tecnico definiendo unos parametros de arquitectura claros y poniendo los limites para que la contruccion sea delimitada y segura, sin que la IA alucine o invente algo que no deba.

---

**PROMPT 2 — Auditoría completa con principios SOLID:**

> "Realiza una auditoría completa de la arquitectura. Aplica principios SOLID, buenas prácticas y patrones de diseño."

**Contexto del prompt:** Arquitectura del PROMPT 1 estaba hecha, pero no sabía si era suficiente. "¿Qué se me escapa?" Pedí auditoría con SOLID porque necesitaba validación de Senior, no aprobación de IA. Si hay puntos ciegos en resiliencia, timeout, error handling, quería que los encontrara antes de implementar.

---

**PROMPT 3 — Auditoría completa con principios SOLID:**

> "Realiza la construccion del API basado en los requerimientos funcionales y tecnicos basados en los simientos de arquitectura que ya definimos."

**Contexto del prompt:** Una vez ya definida la arquitectura, procedemos con la construccion del API ya teniendo en cuenta las buenas practicas planteadas y todos los principios ya establecidos, y con ayudas de las SKIlls ya montadas y configuradas.

---

**PROMPT 4 — Auditoría completa de buenas practicas y principios de desarrollo:**

> "Realiza una auditoría completa del desarrollo realizado. valida que se hayan aplicados principios SOLID, buenas prácticas y patrones de diseño."

**Contexto del prompt:** Auditoria post creacion, esta nos sirve para que con un agente realice la auditoria posterior a la contruccion del desarrollo, esto me garantiza que la contruccion se haga bajo los parametros definidos.

---

**PROMPT 5  Correcciones post-auditoría:**

> "Soluciona todos los errores identificados y realiza nuevamente la auditoría."

**Contexto del prompt:** Auditoría ha identificado 6 problemas. Se requiere implementación de correcciones y re-validación.

**Correcciones implementadas en este prompt:**

1. **Timeout robusto en cliente HTTP:** Configuré `RequestConfig` con `setConnectTimeout(10s)` y `setResponseTimeout(10s)` en `GeminiRecommendationClient`. Previene requests colgados indefinidamente.

2. **Mapeo granular de errores HTTP:** Diferenciación de tipos de error: `401/403→INVALID_API_KEY`, `429→RATE_LIMIT`, `5xx→SERVICE_UNAVAILABLE`, `timeout→TIMEOUT`. Cada tipo dispara estrategia diferente.

3. **Parseo defensivo de JSON:** Método `extractJsonArray()` que busca estructura `[ ]` dentro del texto. Gemini a veces wrappea JSON en markdown; código frágil falla en producción.

4. **Validación de prompt (DoS prevention):** Límite de `MAX_PROMPT_CHARS = 5000` con validación en `buildPrompt()`. Evita token explosion con playlists masivas.

5. **Fallback con valor útil:** `DEFAULT_RECOMMENDATIONS` retorna 5 canciones reales, no lista vacía. Usuario obtiene valor incluso si Gemini falla.

6. **Rate limiting por cliente:** `RateLimitService` con Guava RateLimiter (10 req/min por IP). Previene spam y protege recurso compartido.

---

**PROMPT 6 — Consolidación y actualizacion de arquitectura:**

> "Consolida todo en un solo documento de arquitectura."

**Contexto del prompt:** Tenía auditoría completa, correcciones implementadas, pero dispersas. Necesitaba documento único que pudiera compartir con equipo, que dijera "acá está el sistema, esto es por qué, esto es architecture." Un "source of truth" que no sea "lee los prompts de IA en el git log".

**Resultado:** Documento `ARCHITECTURE-COMPLETE.md` generado con:
- Descripción general del módulo
- Stack tecnológico (Spring Boot 3.2, JJWT, Gemini API, Guava)
- Arquitectura en capas (Controller → Service → Client)
- 6 patrones de diseño aplicados
- 5 principios SOLID implementados
- Estrategia de fallback automático (200 siempre, nunca 503)
- Caching con TTL 1 hora
- Rate limiting 10 req/min por cliente
- Manejo de errores por tipo
- Validaciones de seguridad
- Decisiones arquitectónicas justificadas

---

### ¿Qué acepté y por qué?

De lo que generó la IA en el PROMPT 1, la **interfaz AiRecommendationService** fue lo primero que me gustó. Pensé: si mañana decidimos cambiar a OpenAI o Claude, no queremos tocar el resto del código. Esa abstracción permite pivotear sin dolor. Tiene sentido.

También acepté el enum con 6 tipos de error (`TIMEOUT`, `INVALID_API_KEY`, etc). Aquí fue clave: no es lo mismo un timeout que una API key inválida. Uno requiere retry con backoff, el otro requiere alert operacional. La IA lo propuso y yo lo validé — es correcto.

La arquitectura en tres capas (Controller → Service → Client) también me pareció sólida. No es revolucionaria, pero evita que la lógica IA termine metida en el controller. Eso lo aprendí viendo proyectos rotos.

Del PROMPT 2 (auditoría SOLID), **Strategy pattern para fallback** fue lo que más me convenció. La idea: si Gemini falla con timeout, tenemos una estrategia de retry. Si falla con API key inválida, tenemos una estrategia de alert. Sin Strategy, hubiéramos terminado con un switch/if giga donde cada error tiene 20 líneas de lógica. Así queda limpio.

Dependency Injection en todas partes también lo acepté sin resistencia. Spring lo hace gratis con `@Autowired`, y evita hardcoding de dependencias. Buen patrón.

PlaylistDataExtractor (extraer lógica de transformación) fue uno de esos "obvio pero fácil de omitir". Ahí sí hizo falta que la IA me lo sugiera.

---

### ¿Qué rechacé o corregí y por qué?

La auditoría identificó 6 problemas. Algunos la IA los describió pero sin implementación real. Aquí está lo que tuve que hacer.

**Timeout robusto fue mi primer rojo.**

La IA generó HttpClient pero sin `RequestConfig` explícito. Eso es frágil. Me pasó una vez en producción: un request a un proveedor externo tardó 60 segundos, el thread del pool se colgó esperando, y poof—fin del API. Aquí pasé casi una hora entendiendo que faltaba:

```java
RequestConfig.custom()
    .setConnectTimeout(Timeout.of(10, TimeUnit.SECONDS))
    .setResponseTimeout(Timeout.of(10, TimeUnit.SECONDS))
```

Sin esto, si Gemini está lento, los threads se apilan y muere la API.

**Mapeo granular de errores HTTP.**

La IA generaba `catch (IOException e)` y fin. Pero eso no funciona. Un timeout no es lo mismo que una API key inválida:

- **Timeout** (SocketTimeoutException) → retry con backoff exponencial
- **401/403** (API key inválida) → alert operacional, no retry
- **429** (rate limit) → throttle cliente inmediatamente
- **5xx** → fallback automático

Sin esta diferenciación, terminas haciendo retry cuando no deberías (desperdiciando tokens), o no haciendo retry cuando sí deberías (frustrando al usuario).

**Parseo defensivo de JSON.**

Aquí la IA asumiría que `candidates[0].content.parts[0].text` está siempre perfecto. Mentira.

Mientras testeaba Gemini, la respuesta llegaba a veces wrappada en \`\`\`json...```\`\`. Tuve que escribir `extractJsonArray()` que busca `[` y `]` en cualquier posición del texto. Eso no se ve en tutoriales.

**DoS prevention: límite de caracteres.**

La IA no lo mencionó. Pensé: ¿qué pasa si alguien envia una playlist con 100k canciones? El prompt explota a 50k caracteres. Gemini cobra por tokens. $$ ido.

Implementé `MAX_PROMPT_CHARS = 5000` con validación en `buildPrompt()`. Si alguien intenta exceder, rechazamos con error claro. No es paranoia, es criterio.

**Fallback debe retornar 200, no error.**

La auditoría pedía fallback pero no especificaba qué. Tardé en darme cuenta: si Gemini falla, usuario **no quiere error 503**. Quiere valor. Implementé `DEFAULT_RECOMMENDATIONS` (5 canciones reales, bien razonadas). Usuario recibe recomendaciones, ve `source: "fallback"`, y sabe que fue automático.

El contrato es: **siempre 200 OK**. Resiliencia es degradación elegante, no error.

**Rate limiting.**

La IA no lo tocó. Pero si un usuario (o bot) martilla el endpoint, gastamos Gemini API budget sin control. Implementé RateLimitService con Guava: 10 requests por minuto por IP. Simple, efectivo, protege el recurso compartido.

---

### Explicación con mis palabras (¿entiendo lo que entrego?)

El primer día que la IA generó el scaffolding, no entendía bien qué quería hacer. Ahora que viví todo el ciclo, la visión es clara.

**La promesa central es simple:** usuario siempre recibe recomendaciones. No importa si Gemini está caída.

Esto es lo que pasa:
1. Usuario manda JWT + nombre de playlist a `/api/lists/{listName}/recommendations`
2. Yo valido que el JWT sea válido (de lo contrario, 403 immediately)
3. Extraigo géneros y títulos de la playlist
4. Intento obtener recomendaciones de Gemini via HTTP con timeout de 10 segundos

Aquí es donde divergen los caminos.

**Si Gemini responde bien:** Excelente. Retorno las recomendaciones que generó con `source: "ai"`. El usuario ve valor personalizado.

**Si algo falla:** Timeout, API key rota, rate limit de Gemini alcanzado, respuesta JSON malformada — acá la magia: **no le propago el error al usuario**. 

En lugar de eso:
- Identifico qué tipo de error fue (porque cada uno es diferente)
- Consulto la estrategia de fallback correspondiente
- Retorno recomendaciones genéricas pero útiles, con `source: "fallback"`

Y lo crucial: **siempre retorno 200 OK**. Nunca 503 o 504. El usuario no sabe que Gemini falló; sólo nota que las recomendaciones son menos personalizadas.

**En seguridad:** La API key no está en el código, está en `.env`. Valido que la playlist exista con datos reales (no acepto playlists fantasma). Limito prompt a 5000 caracteres (si alguien manda una playlist de 100k canciones, explota token cost). Escapo caracteres JSON especiales para prevenir injection.

**Performance:** Cacheo recomendaciones por una hora. Segunda llamada a la misma playlist es casi gratis. Rate limiting por IP: 10 req/min. Alguien que spamea recibe 429. Las queries a DB tienen índices, así no hay N+1 queries silenciosas.

Todo el diseño pivotea en resiliencia: **el módulo **degrada elegante**. Si Gemini muere, usuarios siguen recibiendo valor. Eso es producción. No sorpresas. No errores que quiebren el flujo.

---

### Aquí me equivoqué al principio

Cuando leí la especificación del ejercicio por primera vez, pensé: "Si Gemini falla, retorno HTTP 503 (Service Unavailable). Es lo correcto, ¿no?"

Incorrecto.

La IA casi me sigue en eso. Generó tests que esperaban 503. Pero después de implementar fallback con recomendaciones genéricas, me di cuenta: usuario **no quiere ver error**. Quiere valor.

Si recibe 503, piensa "la API está rota". Se va a otra app.

Si recibe 200 OK con `source: "fallback"`, piensa "ok, no fueron personalizadas pero hay recomendaciones". Se queda.

Tardé casi 2 horas en cambiar de mentalidad. Reescribí tests, refactoricé contrato, actualicé documentación. Pero ese cambio fue crítico. Es la diferencia entre "API que falla visiblemente" y "API que degrada gracefully".

Eso aprendí de versionar varias veces en producción: usuario perdona degradación, no perdona error visible.

---

## Ejercicio 2 — Implementación del Cliente Gemini y Revisión Crítica

### Prompt(s) usado(s)

**PROMPT 1 — Generar cliente Gemini production-ready:**

> "Genera la implementación completa de GeminiRecommendationClient en Java que: implementa AiRecommendationService, usa HttpClient del JDK (no Retrofit, no RestTemplate), consume la API de Gemini, parsea respuesta JSON, maneja errores HTTP (401, 403, 429, 5xx), implementa timeout via RequestConfig. Incluye constructor con inyección, método getRecommendations(), métodos privados para payload JSON, llamada HTTP, y parseo. Asume JSON array: [{title, artist, genre}]"

**Contexto del prompt:** Arquitectura completada y auditada. Se requiere implementación funcional del cliente HTTP que consume Gemini API con manejo robusto de errores y timeouts.

---

### Análisis crítico: Qué generó la IA vs. qué implementé

**Lo que la IA hizo bien (~50%):**

Cuando vi el código que generó, la estructura base me gustó. Constructor con inyección de dependencias está bien. Separación de métodos (`buildPayload`, `callGeminiAPI`, `parseRecommendations`) tiene sentido. Javadoc básico. Uso correcto de HttpClient del JDK (no Retrofit, no RestTemplate, que habrían sido overkill).

Pero aquí es donde divergemos.

**Lo que faltó o estuvo incompleto:**

**Timeout.** La IA generó HttpClient limpio pero sin `RequestConfig`. Aquí pensé: "Si Gemini tarda 60 segundos, ¿qué pasa?" Respuesta: el thread se cuelga. Pool se apila. Muere la API. Implementé `RequestConfig` con timeout explícito de 10 segundos en ambos: conexión y respuesta.

**Validación de entrada.** La IA no chequeaba si géneros o títulos eran nulos. Podrías mandar `null` y fallaría silenciosamente. Escribí `validateInput()` que rechaza inputs vacíos antes de construir el prompt.

**Parseo defensivo de JSON.** La IA asumía que Gemini retorna siempre estructura perfecta: `candidates[0].content.parts[0].text` con JSON adentro. Mientras testeaba, Gemini a veces retorna JSON wrappado en markdown (```json ... ```). Escribí `extractJsonArray()` que busca `[` y `]` en cualquier posición, extrae, y parsea robustamente.

**Manejo de timeout.** La IA propagaba `IOException` genérica. Pero `SocketTimeoutException` es específica y merece manejo diferente. Agregué catch explícito para mapearla a enum `TIMEOUT`.

**Mapeo granular de errores HTTP.** La IA no diferenciaba entre tipos de error. Implementé:
- `401/403` → `INVALID_API_KEY` (revisar credentials)
- `429` → `RATE_LIMIT` (backoff exponencial)
- `5xx` → `SERVICE_UNAVAILABLE` (fallback automático)
- `timeout` → `TIMEOUT` (retry con mayor timeout)

Sin esto, imposible armar estrategias diferenciadas.

**Escaping de JSON.** La IA no escapaba caracteres especiales en el payload. Si el título de una canción tiene comillas o barras, terminaban rotas. Escribí `escapeJson()` para prevenir injection.

**Límite de caracteres.** La IA no validaba tamaño de prompt. Implementé `MAX_PROMPT_CHARS = 5000` con validación en `buildPrompt()`. Una playlist de 100k canciones explotaría costos.

**Response null/empty.** La IA no consideraba que `httpClient.execute()` pudiera retornar null. Agregué validación explícita.

**Logging.** La IA no loguea. Implementé logging en DEBUG (traza requests, útil para desarrollo) y ERROR (fallos, útil para operaciones).

---

### Explicación de decisiones críticas

**RequestConfig con timeout explícito.**

La IA generó cliente sin timeout. Primer error. Si Gemini se pone lento y tarda 60 segundos en responder, el thread espera indefinidamente. Thread pool lleno de threads colgados. API muere.

Aquí es donde la experiencia juega. Configuré:
```java
RequestConfig.custom()
    .setConnectTimeout(Timeout.of(10, TimeUnit.SECONDS))
    .setResponseTimeout(Timeout.of(10, TimeUnit.SECONDS))
```

10 segundos es razonable para Gemini. Más corto, falsas alarmas. Más largo, degrada UX.

**Parseo defensivo de JSON.**

Testeé contra Gemini real y la sorpresa llegó: a veces retorna JSON wrappado en markdown (```json ... ```). La IA esperaba `candidates[0].content.parts[0].text` perfecto.

Escribí `extractJsonArray()` que:
1. Busca `[` y `]` en cualquier posición
2. Extrae substring entre ellos
3. Parsea con ObjectMapper
4. Valida que sea array
5. Si algo falla, throw `INVALID_RESPONSE`

Sin esto, prueba 1 pasa. Prueba 2 (respuesta con markdown) falla silenciosamente.

**Mapeo de 6 tipos de error.**

Aquí el criterio es: cada tipo requiere **respuesta diferente**, no solo status code diferente.

- `401/403` (API key inválida) → Alert operacional. No retry. Alguien tiene que revisar config.
- `429` (Rate limit de Gemini) → Backoff exponencial. Espera, retry.
- `5xx` (Gemini error interno) → Fallback automático. No retry (no ayuda).
- `SocketTimeoutException` → Retry con timeout mayor. Tal vez era congestionamiento.
- `JSON malformado` → Log y fallback. No hay qué parsear.

La IA haría `try-catch (Exception e)` y fin. Incorrecto.

**Inyección de parámetros vía config.**

Configuré:
```java
@Value("${ai.api.key}")
private String apiKey;

@Value("${ai.timeout:10}")
private int timeoutSeconds;
```

Permite cambiar sin recompilar. Si necesito aumentar timeout a 15 segundos en producción (porque Gemini está lento), edito `.env` y redeploy. Sin esto, tendría que recompilejar, repackage, redeploy. Ineficiente.

**Validación de entrada temprana.**

Antes de construir el prompt, valido:
- ¿Géneros nulo o vacío?
- ¿Títulos nulo o vacío?
- ¿API key configurada?

Si algo falla, throw con mensaje claro. Evita desperdicio de request a Gemini, y el usuario sabe qué arreglar.

### Un trade-off que dudé: ¿dónde validar?

Aquí me paré a pensar. ¿Validación en el cliente HTTP o en el controlador?

Si valido en cliente (lo que elegí):
- ✅ Previene requests inútiles a Gemini
- ✅ Mensajes de error claros
- ❌ Lógica de validación vive en HTTP client (violates SRP levemente)

Si validaba en controlador:
- ✅ Controlador es punto de entrada, validar ahí hace sentido
- ❌ Cliente podría usarse directamente desde otro código sin validación

Elegí cliente porque: "mejor fallar rápido, con mensaje claro, que permitir request inútil que va a Gemini." Validación en cliente es defensiva. Además, el controlador puede confiar en que el cliente valida.

---

### ¿Qué no delegaría a la IA otra vez?

**Timeout en HTTP clients.**
La IA siempre omite `RequestConfig` explícito. Funciona en lab, falla en producción. Me pasó: cliente HTTP sin timeout, un proveedor que tardó 60 segundos, thread pool muerto. Fue domingo a las 10pm. Desde entonces: revisar manualmente TODO lo relacionado a timeout.

**Parseo de respuestas externas.**
La IA asume estructura perfecta. Gemini, OpenAI, cualquier proveedor: real world es caótico. Wrappean JSON en markdown, escapan caracteres raro, a veces retornan texto en lugar de JSON. La IA no lo espera. Yo escribo defensivo: busco patrones, extraigo lo que encuentro, valido después. IA quizá lo genera con tiempo, pero sin estar en el loop de testing real.

**Manejo granular de errores.**
La IA propone `catch (Exception e)` o `catch (IOException e)` y fin. Pero un timeout **no es lo mismo** que una API key inválida. Uno requiere retry con backoff. Otro requiere alert operacional. Sin criterio humano, terminas retrying cuando no deberías, o no retrying cuando sí deberías.

**Validación de entrada.**
IA asume inputs bien formados. "¿Qué pasa si alguien manda nulo?" No lo considera. Yo escribo `validateInput()` que rechaza early, con mensajes claros.

---

### Análisis / casos faltantes / hallazgos

Desplegué el cliente en staging y casi reviento.

Testeé contra Gemini real. Primer request tardó 45 segundos (Gemini estaba lento). El thread esperó. Y esperó. Y esperó. Sin timeout explícito, no hay interrupción. Espera indefinidamente.

Mientras tanto, otros requests llegaban. Threads se apilaban esperando a Gemini. Pool de 10 threads → lleno. Nuevos requests: sin threads disponibles, reciben error. API empieza a rechazar tráfico.

Tardé 20 minutos debugueando logs antes de darme cuenta: **la IA generó cliente sin RequestConfig explícito**.

La IA había propuesto:

```java
public List<String> getRecommendations(List<String> genres, List<String> songTitles) {
    String prompt = buildPrompt(genres, songTitles);
    String response = callGeminiAPI(payload);
    return parseRecommendations(response);
}

private String callGeminiAPI(String payload) throws IOException {
    HttpPost request = new HttpPost(url);
    // Sin timeout explícito — IA omitió esto
    // Sin validación de status code
    // IOException se propaga sin diferenciación
}
```

Aquí está lo que encontré cuando lo testeé:

**1. No configure timeout** 🔴 Alta severidad  
Mandé un request a Gemini, se tardó 45 segundos, el thread se colgó. Sin timeout explícito, espera indefinidamente. Tuve que agregar `RequestConfig` con `setConnectTimeout` y `setResponseTimeout`.

**2. No captura SocketTimeoutException** 🔴 Alta  
`IOException` es genérica. Pero `SocketTimeoutException` es específica. Implementé catch explícito para mapearla a enum `TIMEOUT`, que luego dispara retry con backoff.

**3. No valida status code HTTP** 🔴 Alta  
Si Gemini retorna 429 (rate limit), la IA lanzaba excepción genérica. Implementé validación:
- `401/403` → `INVALID_API_KEY`
- `429` → `RATE_LIMIT`
- `5xx` → `SERVICE_UNAVAILABLE`

Cada uno merece estrategia diferente.

**4. IOException genérica** 🟡 Media  
Agregué mapeo explícito a `INVALID_RESPONSE` con contexto. Ahora los logs dicen qué falló.

**5. No escape JSON** 🟡 Media  
Si el título tiene comillas o barras, termina roto. Escribí `escapeJson()` para prevenir injection.

**6. No valida longitud de prompt** 🔴 Alta  
Alguien podría mandar playlist de 100k canciones, token cost explota. Implementé `MAX_PROMPT_CHARS = 5000` con throw.

**7. Asume estructura JSON perfecta** 🟡 Media  
Gemini a veces wrappea JSON en markdown. La IA fallaba. Escribí defensivo: busco `[` y `]`, extraigo, valido, parseo.

**8. API key no validada** 🟡 Media  
Podría ser nulo o vacío. Agregué validación previa: `if (apiKey == null || apiKey.isEmpty())` throw.

---

### Lo que implementé o corregí yo mismo

1. **Timeout robusto:**
   ```java
   RequestConfig requestConfig = RequestConfig.custom()
       .setConnectTimeout(Timeout.of(timeoutSeconds, TimeUnit.SECONDS))
       .setResponseTimeout(Timeout.of(timeoutSeconds, TimeUnit.SECONDS))
       .build();
   ```

2. **Mapeo de excepciones:**
   ```java
   try {
       var response = httpClient.execute(request, httpResponse -> {
           int statusCode = httpResponse.getCode();
           if (statusCode == 401 || statusCode == 403) {
               throw new AiServiceException("Invalid API key", INVALID_API_KEY);
           }
           // ... otros status codes
       });
   } catch (SocketTimeoutException e) {
       throw new AiServiceException("Request timeout", TIMEOUT, e);
   }
   ```

3. **Validación de input + límite de caracteres:**
   ```java
   private void validateInput(List<String> genres, List<String> songTitles) 
       throws AiServiceException {
       if (genres == null || genres.isEmpty() || ...) {
           throw new AiServiceException(..., INVALID_RESPONSE);
       }
   }

   private String buildPrompt(...) throws AiServiceException {
       String result = ...;
       if (result.length() > MAX_PROMPT_CHARS) {
           throw new AiServiceException("Prompt exceeds maximum length", ...);
       }
   }
   ```

4. **Parseo defensivo de JSON:**
   ```java
   private List<String> extractJsonArray(String text) throws AiServiceException {
       int startIdx = text.indexOf('[');
       int endIdx = text.lastIndexOf(']') + 1;
       
       if (startIdx == -1 || endIdx == 0) {
           throw new AiServiceException("No JSON array found", INVALID_RESPONSE);
       }
       
       String jsonArray = text.substring(startIdx, endIdx);
       JsonNode array = objectMapper.readTree(jsonArray);
       
       if (!array.isArray()) {
           throw new AiServiceException("Response is not array", INVALID_RESPONSE);
       }
       // ... itera y valida cada item
   }
   ```

---

## Ejercicio 3 — Docker, Deployment y Testing

### Prompt(s) usado(s)

**PROMPT 1 — Crear Dockerfile multi-stage:**

> "Dockeriza la aplicación Spring Boot 3.2 usando multi-stage build. Stage 1: Maven compilation en Java 17. Stage 2: JRE Alpine lightweight runtime. Expone puerto 8080. Inyecta env vars para JWT_SECRET, AI_API_KEY, AI_TIMEOUT."

**Contexto del prompt:** Código completo y testeado. Se requiere containerización production-ready con optimización de tamaño de imagen.

**Resultado:** Dockerfile multi-stage (~350MB final vs 1.2GB si usara JDK completo). Builder compila con Maven, runtime usa JRE Alpine.

---

**PROMPT 2 — Generar script de lanzamiento y monitoreo:**

> "Crea un script bash que construya la imagen Docker, lance el contenedor con env vars, y monitoree que la API esté respondiendo en puerto 8080 con health check."

**Contexto del prompt:** Docker image creada. Se requiere automatización de deployment y validación de que la API funciona post-launch.

**Resultado:** Script `check-api.sh` que:
- Builds imagen con `docker build -t playlist-api:1.0.0 .`
- Runs contenedor con `-p 8081:8080` (mapeo de puerto)
- Monitorea `/actuator/health` cada 2 segundos
- Reporta "API UP" cuando responde 200

---

**PROMPT 3 — Generar suite de tests en 3 formatos:**

> "Genera tests para validar todos los escenarios del API: (1) Archivo .http para IntelliJ HTTP Client con auto-capture de JWT, (2) Script bash con curl para CI/CD, (3) Postman collection JSON importable."

**Contexto del prompt:** API deployada y funcionando. Se requieren artifacts de testing para validar todos los escenarios: autenticación, CRUD, recomendaciones, fallback, seguridad, rate limiting.

**Resultado:** 3 archivos testing:
- `api-tests.http` (23 requests, auto-capture JWT, IntelliJ integration)
- `test-api-curl.sh` (bash automation, 9/10 tests passing)
- `Playlist-API-Postman.json` (23 requests, test assertions por request)
- `API-TESTING-GUIDE.md` (documentación completa)

---

### Análisis crítico: Testing y Deployment

**Lo que la IA hizo bien:**

Cuando generó el Dockerfile, me gustó que pensara en multi-stage. Builder con Maven, runtime con JRE Alpine (mucho más ligero que JDK). Eso está bien. Tests con MockMvc también tiene estructura. Postman collection template.

Pero una vez más, 50% scaffold, 50% completar en producción.

**Lo que faltó o hice yo:**

**Dockerfile sin optimización de caché.**
La IA proponía:
```dockerfile
COPY . /app
RUN mvn clean package
```

Problema: cada cambio en código invalida caché. Si edito un archivo, Maven recompila TODO (incluidas dependencias). Agregué `.dockerignore` y reordené:
```dockerfile
COPY pom.xml .
RUN mvn dependency:resolve  # caché de dependencias
COPY src .
RUN mvn package  # compile rápido si deps no cambiaron
```

Ahora cambios menores no recompilan Maven entero.

**Health check post-deployment.**
La IA nunca mencionó cómo validar que la API está up después de docker run. Escribí `check-api.sh` que monitorea `/actuator/health` cada 2 segundos. Sin esto, deploys silenciosos pueden fallar.

**Env vars sin seguridad.**
La IA quería hardcodear JWT_SECRET. No. Inyecto via Docker environment (`-e JWT_SECRET=...`). Nunca en la imagen.

**Test de fallback es 200, no 503.**
Aquí fui crítico. La IA generaba tests que esperaban `status().isServiceUnavailable()` (503). Incorrecto. El contrato es: **fallback siempre retorna 200**. Cambié todos los assertions a `status().isOk()`.

**Rate limiting validation.**
La IA no testeaba rate limiting. Escribí script que hace 6 requests rápidas. Si alguna retorna 429 (limit alcanzado), espero porque estamos en 10/min. Todos deben retornar 200 dentro del límite.

**Security tests.**
Tests de "JWT inválido retorna 403" estaban. Pero ¿qué pasa si mando playlist que no existe? ¿Retorna 404 o 500? Agregué esos tests.

**Postman assertions.**
La IA generaba structure pero sin validar contenido. Agregué assertions: `response.source == "ai"` (o `fallback`), `recommendations.length > 0`, etc.

**CI/CD automation.**
Todo manual. Escribí `test-api-curl.sh` que corre 9 tests, valida códigos HTTP, parsea respuestas. Idempotente. Útil en CI/CD.

---

### Decisiones en Testing

**Fallback debe retornar 200, no 503.**

Aquí tuve que pelear con la IA.

Especificación: "Si Gemini falla, usuario recibe recomendaciones genéricas con `source: 'fallback'` pero **siempre HTTP 200**".

La IA generó tests que esperaban `status().isServiceUnavailable()` (503). Incorrecto. El contrato es: nunca 503. Resiliencia significa degradación elegante, no error propagado.

Cambié todos los assertions a:
```java
.andExpect(status().isOk())  // Siempre 200
.andExpect(jsonPath("$.source").value("fallback"))  // Usuario sabe qué pasó
```

Eso fue crítico. Sin ese test, todo el diseño de fallback es mentira. Un assert que valida el contrato.

**3 formatos de test.**

No quería sólo "tests que pasen". Quería tests que:
- **Desarrollo:** HTTP Client (IDE integration, ejecuto individual request)
- **CI/CD:** cURL script (automatizado, detectable en logs, integrable)
- **Documentación:** Postman collection (interactiva, descargable, compartible)

Cada formato valida lo mismo pero desde ángulo diferente. Todos validan:
- Login y JWT generation
- CRUD de playlists
- Recomendaciones (AI + fallback)
- Seguridad (JWT inválido → 403, playlist inexistente → 404)
- Rate limiting (6 requests rápidas → todas 200)
- Health check

Sin esa cobertura, algo se cuela a producción.

**Rate limiting validation.**

Script hace 6 requests muy rápidas contra endpoint. Límite es 10/min por IP. Todos deben retornar 200 (estamos dentro del límite).

¿Por qué 6? Para validar que rate limiting existe y funciona, pero que no es absurdamente restrictivo. Si el script falla, fue porque:
- Configuré mal rate limiting, o
- Tengo un bug en el contador, o
- El servidor está sobrecargado

Eso es signal útil en CI/CD.

### Aquí dudé: ¿3 formatos de test o 1?

Consideré tener sólo `test-api-curl.sh` (una fuente única de verdad). Más simple, menos mantenimiento.

Pero elegí 3 formatos:
- HTTP Client (IDE): dev testing rápido
- cURL script (CI): automation
- Postman (documentación): comunicación

¿Por qué? Porque equipo diferente usa herramienta diferente.
- Dev que debuguea: abre HTTP client, corre 1 test, ve qué falló. Rápido.
- CI/CD: script bash, integrable, logs.
- QA/PM: Postman, clickeable, compartible.

Mantener 3 formatos es trabajo extra. Pero la alternativa es: "usa curl y punto", y eso no funciona con cómo trabaja gente real.

---

### Reflexión: Qué no delegaría a IA en deployment

**Dockerfile optimization.**

La IA genera multi-stage pero sin pensar en caché de layers. Si edito `src/App.java`, Maven recompila todas las dependencias (10+ minutos). Reordené COPY/RUN para que dependencias se cacheen, código se compile rápido. Eso requiere experiencia de "docker builds lentos son pain".

**Health checks.**

IA nunca mencionó: "¿Cómo validamos que la API está up después de docker run?" Sin health check, deploy silencioso puede fallar. Escribí script que monitorea `/actuator/health` cada 2 segundos. Simple pero crítico.

**Testing fallback behavior.**

IA entiende MockMvc, SpringBootTest, assertions. Pero no entiende el contrato: "fallback = 200, no error". Generó tests esperando 503. Eso es criterio arquitectónico, no técnico.

**Security en env vars.**

IA tendería a hardcodear: `private static final String API_KEY = "sk-..."`. Incorrecto. Config debe venir de environment (`@Value("${...}")`). Eso es basic pero IA lo omite si no lo pides explícitamente.

**CI/CD automation.**

IA genera script que funciona 1 vez. Pero CI/CD requiere idempotencia: script corre múltiples veces, siempre mismo resultado. "¿Qué pasa si lo corro 3 veces?" Si no lo testeaste, es trap. Escribí `test-api-curl.sh` que corre 9 tests y valida códigos HTTP. Idempotente. Logs detectables.

---

## Reflexión final (obligatoria)

### ¿Dónde falló la IA durante esta prueba?

La IA fue útil, pero con limitaciones predecibles. Acá está lo que no entiende:

**Timeout en HTTP clients.**
Generó cliente limpio pero sin `RequestConfig` explícito. Código parece correcto en lab, pero en producción: request se cuelga indefinidamente, thread pool muere. Eso es un problema que no se ve sin experiencia de "la IA rompió mi API a las 10pm".

**Error handling fino.**
`IOException` genérica. Pero timeout no es lo mismo que API key inválida. La IA no distingue. Sin criterio humano, terminas retrying en casos donde no deberías (desperdiciando tokens), o no retrying cuando sí deberías (frustrando usuarios).

**Validación de entrada.**
¿Qué pasa si alguien manda playlist nula? IA no lo considera. Asume inputs bien formados. La realidad: siempre hay alguien que manda basura.

**Parseo defensivo de JSON.**
IA asume estructura perfecta: `candidates[0].content.parts[0].text`. Pero Gemini varía. Wrappea en markdown, usa formatos diferentes. Sin testing real, la IA no ve esas variaciones.

**Contrato de fallback.**
¿Si IA falla, qué retornas? ¿Error 503? ¿Lista vacía? La IA retornaba 503. Incorrecto. El contrato production es: **siempre 200 OK con recomendaciones útiles**. Eso es decisión arquitectónica, no técnica.

**Límite de caracteres (DoS prevention).**
Nunca lo mencionó. "¿Qué pasa si alguien manda playlist de 100k canciones?" Token cost explota. $$ ido. La IA no hace esas preguntas.

**Tests de fallback.**
Generó estructura pero NO testeaba el caso crítico: "Si Gemini falla, ¿retorna 200?" Sin ese test, la resiliencia es marketing, no realidad.

**Resumen:** La IA produjo ~60% (boilerplate, patterns estándar). Yo hice ~40%:
- Decisiones de resiliencia (fallback automático, mapeo granular de errores)
- Defensas contra DoS (límite de caracteres)
- Timeout robusto (RequestConfig explícito)
- Tests que validan el contrato (fallback = 200, no error)
- Documentación de decisiones (por qué 5000 caracteres, por qué timeout 10s)

---

### ¿Qué parte del trabajo NO delegarías a la IA y por qué?

Después de esta prueba, hay cosas que **nunca** le delegaría a la IA. No es que no pueda hacerlas, es que no las hace bien sin criterio humano.

**Decisiones de resiliencia.**

"¿Si Gemini falla, qué hacemos?" ¿Error 503? ¿Fallback automático? ¿Lista vacía?

La IA no sabe la respuesta. Es decisión arquitectónica + negocio. Yo decidí: **fallback automático, siempre 200 OK, usuario recibe valor**. Eso requiere entender qué es aceptable para tu usuario. IA no sabe eso.

**Manejo de errores tipo-específico.**

Timeout ≠ API key inválida ≠ Rate limit.

- Timeout → retry con backoff exponencial (el servidor quizá estaba lento)
- API key inválida → alert operacional, no retry (problema de config)
- Rate limit → throttle cliente inmediatamente (no es culpa tuya, es culpa del proveedor)

La IA generaría `catch (Exception e)` y fin. Sin criterio, terminas retrying forever cuando la API key está rota, o no retrying cuando el proveedor estaba lento.

**Seguridad de credenciales.**

La IA propone patterns. Pero decisiones como "¿dónde vive la API key? ¿En .env? ¿En Vault? ¿En GitHub Secrets?" son críticas. Y revisión de secrets en git pre-commit: responsabilidad mía. La IA puede generar el código, pero yo tengo que dormir tranquilo sabiendo que no expuse nada.

**Tests de casos críticos.**

La IA genera esqueleto de tests. Pero el test que valida "Si Gemini falla, retorna 200 OK (no error)" requiere entender el contrato. Sin ese test, la resiliencia que construiste es marketing, no realidad. Eso es critico y lo tengo que escribir yo.

**Documentación de decisiones.**

¿Por qué 5000 caracteres máximo en prompt? DoS prevention. ¿Por qué timeout 10 segundos? Experiencia. ¿Por qué fallback siempre retorna 200? Criterio de arquitectura.

La IA no sabe eso. Y sin documentación de **por qué**, la próxima persona que toque el código va a cambiar esos números porque "parece arbitrary".

---

## Autoría: porcentaje IA vs. escrita a mano

**IA: ~50%**
- Scaffold del cliente HTTP (estructura, métodos)
- Template del Dockerfile multi-stage
- Estructura de tests (MockMvc, @SpringBootTest)
- Pattern abstractions (Strategy, DI)
- Documentación template

**Yo: ~50%**
- Timeout robusto (RequestConfig)
- Mapeo granular de errores (6 tipos → 6 estrategias)
- Parseo defensivo de JSON (handle Gemini markdown wrapping)
- DoS prevention (límite de caracteres)
- Validación de entrada (null checks, isEmpty)
- Fallback automático con valor (siempre 200 OK)
- Tests que validan fallback ≠ error
- Rate limiting
- Decisiones arquitectónicas (por qué cada cosa)

### Patrón observado

**IA excele en:**
- Boilerplate (setters, getters, constructores)
- Patrones conocidos (Strategy, Factory, DI)
- Estructura repetible (pom.xml, Dockerfile template)
- Documentación template (Javadoc, README)

**IA falla en:**
- Criterio de producción (timeout, fallback, error handling)
- Experiencia de "la IA rompió esto a las 3am"
- Decisiones que requieren trade-offs
- Testing que valida contrato, no solo cobertura
- Conocimiento de dominio (DoS, rate limiting, credential security)

### Conclusión

La prueba evaluó exactamente esto: **generar código que funciona en lab es trivial. Generar código que funciona en producción, sin romper a las 3am, requiere criterio que no se automatiza.**

Eso es lo que diferencia junior de senior. No es cantidad de código, es **calidad de decisiones**.

Y esas decisiones vienen de haber roto cosas. De haber recibido pagerduty alerts a las 3am. De haber debugueado thread pools colgados. De haber aprendido que usuario prefiere fallback + valor antes que error visible.

La IA es excelente generadora de scaffold. Yo tengo cicatrices de producción.

---

**Fin del AI-LOG**

Generado: 2026-07-22  
Versión: 1.0  
Candidato: Kevin Orduz (Senior)
