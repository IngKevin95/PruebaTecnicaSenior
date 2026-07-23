**Prueba Teórica — Desarrollador Java | SENIOR Nombre:** \_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_ **Fecha:** \_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_ 

Instrucciones: Responde razonando cada respuesta. Este nivel evalúa concurrencia,  diseño, internals de la JVM, seguridad, transacciones, rendimiento, SQL avanzado y  criterio de arquitectura. Se valora más la justificación que la respuesta literal. Duración  estimada: 75–90 minutos. 

**Parte A — Java avanzado y JVM** 

**1\.** ¿Cuál es el resultado y por qué? 

public class Test {   
 public static void main(String\[\] args) {   
 Object o \= new int\[\]{1, 2, 3};   
 System.out.println(o instanceof int\[\]);   
 System.out.println(((int\[\]) o).length);   
 }   
} 

• A. true 3 

• B. false 3 

• C. Error de compilación 

• D. Excepción en tiempo de ejecución 

**2\.** Sobre el modelo de memoria de la JVM, selecciona todas las **verdaderas**: • A. Los objetos se almacenan en el *heap*; las variables locales y referencias, en el *stack*. • B. El *garbage collector* libera memoria de objetos sin referencias alcanzables. • C. La palabra clave final garantiza que el objeto referenciado es inmutable. • D. Una variable static pertenece a la clase, no a la instancia. 

**3\.** ¿Por qué String es inmutable en Java? Menciona al menos dos beneficios concretos de esa  decisión de diseño. 

**4\.** Explica la diferencia entre \==, equals() y hashCode(). ¿Qué contrato debe cumplirse entre equals() y hashCode() y qué pasa si lo rompes en una clase que usas como clave de un  HashMap? 

**Parte B — Concurrencia** 

**5\.** ¿Cuál de estas afirmaciones sobre concurrencia es **correcta**? 

• A. synchronized y volatile resuelven exactamente el mismo problema. • B. volatile garantiza visibilidad entre hilos pero **no** atomicidad de operaciones   
compuestas (ej. i++). 

• C. Un HashMap es seguro para uso concurrente sin sincronización. 

• D. ConcurrentHashMap bloquea todo el mapa en cada escritura. 

**6\.** Tienes un contador compartido entre múltiples hilos que solo se incrementa. ¿Qué opción es la  más adecuada y eficiente? 

• A. int con synchronized en cada acceso 

• B. AtomicInteger 

• C. volatile int 

• D. Integer normal 

**7\.** Explica qué es un **deadlock**, da un ejemplo de cómo se produce y menciona una estrategia para  prevenirlo. 

**Parte C — Diseño y arquitectura** 

**8\.** ¿Qué patrón de diseño describe: "garantizar que una clase tenga una única instancia y  proporcionar un punto de acceso global a ella"? 

• A. Factory 

• B. Singleton 

• C. Observer 

• D. Strategy 

**9\.** Menciona los principios **SOLID** y explica con un ejemplo el principio de **Inversión de  Dependencias (D)**. 

**10\.** En una API REST que recibe alto tráfico, describe al menos **tres** estrategias para mejorar el  rendimiento y la escalabilidad (a nivel de aplicación y/o datos). 

**Parte D — Seguridad y transacciones** 

**11\.** Sobre **JWT (JSON Web Token)**, selecciona todas las **verdaderas**: 

• A. El payload de un JWT está cifrado por defecto y nadie puede leerlo. 

• B. La firma permite verificar que el token no fue alterado. 

• C. Almacenar datos sensibles en el payload sin cifrar es un riesgo. 

• D. Un JWT robado puede reutilizarse hasta que expire si no hay mecanismos adicionales. 

**12\.** En el contexto de transacciones, ¿qué significan las propiedades **ACID**? Explica brevemente  cada una.  
**13\.** ¿Qué problema previene un nivel de aislamiento de transacción más estricto y qué desventaja  introduce? Menciona un fenómeno concreto (ej. *dirty read*, *phantom read*). 

**Parte E — SQL avanzado** 

Modelo de datos: 

PERSONA(id\_persona PK, nombre, email, id\_ciudad FK, id\_pais FK) CIUDAD(id\_ciudad PK, nombre\_ciudad) 

PAIS(id\_pais PK, nombre\_pais) 

**14\.** Escribe una consulta que devuelva el **nombre, email, ciudad y país** de todas las personas que  viven en ciudades **distintas de Medellín y Bogotá** y cuyo **email termine en .com**. 

**15\.** Escribe una consulta que devuelva, **por cada país**, el nombre del país y la **cantidad de  ciudades** que tiene registradas, incluyendo los países que no tienen ninguna ciudad (deben aparecer  con 0). 

**16\.** Usando una **función de ventana** (window function), escribe una consulta que numere a las  personas dentro de cada país ordenadas alfabéticamente por nombre (es decir, un ranking reiniciado por país).