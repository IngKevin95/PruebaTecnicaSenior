**Módulo de IA — Prueba Técnica SENIOR** 

**Para el candidato.** Este módulo complementa la prueba práctica (API REST /lists con Maven, JPA, JWT, H2, integración con Spotify y front) y la teórica. A nivel Senior, la IA deja de ser solo una herramienta de apoyo y pasa a ser **parte de la solución**.  Evaluamos tu capacidad de **integrar IA en un sistema real** con seguridad, resiliencia y  buen criterio de arquitectura. 

**Reglas del módulo** 

• Uso de asistentes de IA obligatorio y esperado. 

• Documenta tu interacción en **AI-LOG.md** (plantilla entregada). 

• Evaluamos arquitectura, seguridad y juicio profesional, no la cantidad de código. • Tiempo estimado: 90–120 minutos. 

**Ejercicio 1 — Endpoint con IA integrada (núcleo del módulo)** Añade a tu API un nuevo endpoint de **recomendaciones**: 

GET /lists/{listName}/recommendations 

**Comportamiento esperado:** 

• Devuelve una lista de canciones o géneros **sugeridos** en función de las canciones que ya  contiene la lista. 

• Debe usar un servicio de IA (un LLM vía API, o embeddings/similitud) para generar las  recomendaciones. 

• Si la lista no existe → 404 Not Found. 

• El endpoint debe estar **protegido por JWT** (igual que el resto de tu API). **Requisitos técnicos de calidad (esto es lo que evaluamos):** 

1\. **Gestión segura de credenciales**: la API key del proveedor de IA NO debe estar  hardcodeada ni subida al repositorio. Usa variables de entorno o configuración externa. 

2\. **Manejo de errores y timeouts**: el proveedor de IA puede fallar, tardar o devolver basura.  Implementa manejo de excepciones y un **timeout**. 

3\. **Fallback**: si la IA no responde, el endpoint debe degradar con elegancia (por ejemplo:  devolver una recomendación por defecto o un 503 controlado con mensaje claro), nunca  tumbar la aplicación. 

4\. **Control de costo/abuso**: comenta o implementa cómo evitarías llamadas excesivas (caché,  límite de tamaño del prompt, rate limiting). Basta con que esté razonado y, si es simple,  implementado. 

5\. **Prompt versionado**: el prompt que envías al modelo debe estar en el código/configuración   
del repositorio, no improvisado. 

Si no tienes acceso a una API de IA de pago, puedes usar un proveedor gratuito/local  (Ollama, Gemini free tier, etc.) o **mockear** el cliente de IA detrás de una interfaz —  pero la arquitectura (interfaz, manejo de errores, fallback, seguridad) debe ser real y  profesional. 

**Ejercicio 2 — Revisión crítica de código generado por IA** 

Pide a un asistente de IA que genere la implementación completa del cliente que consume el  servicio de IA del Ejercicio 1\. 

**Lo que debes hacer en AI-LOG.md:** 

1\. Pega el prompt y el código generado. 

2\. Realiza una **revisión de código** como lo haría un Senior e identifica los problemas que  consideres relevantes. 

3\. Describe los cambios que aplicaste sobre la propuesta de la IA. 

**Ejercicio 3 — Tests e integración** 

1\. Usa IA para generar tests del nuevo endpoint, incluyendo el **caso de fallo del proveedor de  IA** (mock que lanza excepción/timeout) y verifica que el fallback funciona. 

2\. En AI-LOG.md, indica qué casos generó la IA y cuáles tuviste que añadir tú. 

**Entregables** 

1\. Endpoint GET /lists/{listName}/recommendations funcionando, protegido  por JWT. 

2\. Cliente de IA con manejo seguro de credenciales, errores, timeout y fallback. 3\. Tests pasando (incluyendo escenario de fallo del proveedor). 

4\. Archivo **AI-LOG.md** completo (prompts, revisión crítica, decisiones). 

5\. README con: 

• Sección **"Autoría IA"** (qué generó IA vs. qué escribiste a mano). 

• Instrucciones para configurar la API key de IA por variable de entorno (sin exponer  el valor real). 

**Cómo se califica (ver guía de evaluación)** 

Además de los criterios generales (prompting, pensamiento crítico, verificación, transparencia), a  nivel Senior pesa fuerte la **integración profesional**: claves seguras, resiliencia   
(errores/timeout/fallback), control de costos y calidad de arquitectura. **Señal de alerta grave**: API  keys expuestas en el repositorio, o un endpoint que tumba la app si la IA falla.