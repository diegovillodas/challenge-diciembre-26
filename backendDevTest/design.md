# Diseño implementado de backendDevTest

## 1. Alcance y decisiones
Base original:6486a1fcd0e3eb8bbc740a2368be2189632e603f. Ejercicio académico e-commerce; arquitectura hexagonal y DDD pragmático aprobados por el usuario. Semántica canónica:constitution.md; requisitos:spec.md; HTTP:api.md; estado/evidencia:tasks.md y compatibility.md.
Un módulo desplegable, consulta sin persistencia, eventos o agregados transaccionales ficticios. Dominio puro: ProductId opaco y ProductDetail inmutable con BigDecimal sin moneda o escala inventadas. availability=false se conserva.

## 2. Estructura main/test
| Zona main | Responsabilidad | Tests análogos |
|---|---|---|
| domain | ProductId, ProductDetail e invariantes contractuales | domain/ProductDetailTest |
| application/port/in | GetSimilarProductsUseCase | Servicio ejercita el contrato |
| application/port/out | SimilarProductsPort y ProductDetailsPort | Clientes separados y dobles de servicio |
| application/service | GetSimilarProductsService: candidatos y resultados útiles ordenados | GetSimilarProductsServiceTest, OriginConfirmationTest, RecommendationDeadlineTest, CandidateLifecycleTest |
| application | AdmissionLimitedRecommendations: límite global | AdmissionLimitedRecommendationsTest y AdmissionConcurrencyTest |
| application/model y error | Resultado con parcialidad y causas sin HTTP | Pruebas de servicio/REST |
| infrastructure/adapter/in/rest y dto | Controlador, ApiExceptionHandler, ProductResponse/ErrorResponse | SimilarProductsControllerTest |
| infrastructure/adapter/out/http | SimilarProductsClient y ProductDetailsClient | Tests de cada cliente, body, cancelación y pool |
| infrastructure/config | Pool/WebClient compartidos y ensamblado | FullHttpIntegrationTest |
Integración completa en raíz del contexto; pruebas de arquitectura en architecture. No crear directorios vacíos para cada interfaz. No hay puentes/tipos antiguos permanentes.

## 3. Dependencias y tecnología
Dominio sin Spring/Reactor/Jackson/HTTP. Aplicación conoce puertos, dominio y Reactor: acoplamiento reactivo explícito para composición/cancelación, no independencia total de librerías. Adaptadores dependen de aplicación, nunca al revés.
WebFlux/WebClient elegidos por fan-out I/O y esperas lentas; no garantiza menor latencia. MVC síncrono es alternativa más simple pero consume hilos durante espera; MVC asíncrono mezcla modelos; virtual threads no resuelven límites de conexiones. No se implementan alternativas duplicadas.
Java25 y BOM Boot4.0.6 seleccionados por recursos y compatibilidad verificada; versiones en compatibility.md. Sin bloqueo, subscribe manual, onErrorContinue o schedulers ad hoc en producción. Harness de prueba sí puede bloquear con límites finitos.

## 4. Flujo y resultado parcial
Admisión -> similarids -> validación/normalización/deduplicación estable -> flatMap con concurrencia C y prefetch1 -> resultados indexados -> scan de estado por suscripción -> corte de presupuesto -> orden final y política.
Se usa array O(N) por petición y acumulación serializada; no lista copiada por cada respuesta O(N²). Al presupuesto quedan recuperables los rápidos terminados detrás de un lento. Se descartan resultados incorporados después del deadline y se cancela pendiente.
No usar flatMapSequential más collectList cancelado: retiene rápidos detrás del lento y puede perder resultados aprovechables. concatMap serializa esperas; zip fijo presupone cardinalidad. No stream público: header y resultado se construyen al finalizar.
Si hay válidos,200 completo/parcial; todos candidatos404,200[] parcial; IDs[] válido,200[] no parcial; sin válidos y técnico,error. Error interno inesperado aborta500. Duplicados normalizados se eliminan por primera posición.
Solo ante similarids404 se consulta origen excepcionalmente, sin reiniciar deadline. Validación de ID del origen también en servicio: discordancia INVALID_PAYLOAD, no acreditar origen ajeno. Candidato404 no significa origen inexistente.

## 5. Dos adaptadores, recursos compartidos
SimilarProductsClient implementa solo candidatos y ProductDetailsClient solo detalle. La frontera anticorrupción está en cada adaptador, no una clase que mezcle capacidades. JsonMapper valida tipos explícitos; enteros exactos; body esperado nunca vacío; errores de respuesta se liberan.
Un WebClient y ConnectionProvider compartidos para un origen HTTP/1.1, configurados por CatalogClientConfiguration. No pool por petición o por método; no retry implícito de Netty. P limita conexiones, no RPS ni límite multi-host/HTTP2.
Se conserva duplicación técnica pequeña de validación de respuesta/clasificación: alternativa helper común por composición pospuesta para no reconstruir adaptador genérico. No superclase de integración. Código compartido se extraerá si reduce cambios duplicados con evidencia y pruebas.

## 6. Capacidad y deadline
Baseline configurable: R256/C3/P128/Q128; acquire75ms/connect200ms/read600ms/call650ms/total800ms; body256KiB, idle30s/life5min. Parámetros experimentales, no SLO u óptimos. Fuente:application.properties y constitution.md D-04.
Admisión CAS inmediata sin cola propia, adquirida al suscribir; Mono.using con cleanup eager e idempotente libera ante éxito/error/cancelación. Rechazo503 sin upstream.
Deadline monotónico compartido; llamada limitada también por restante. Antes de candidatos, timeout504; durante detalles, snapshot útil parcial o error sin válidos. No timeout exterior que pierda snapshot. ResponseTimeout de lectura no representa conexión/DNS/llamada/caso completo.
Pool lleno/espera vencida es capacidad de candidato; no aborta resultados útiles. Sin válidos: timeout > capacidad > upstream. Cancelar no garantiza detener procesamiento remoto. Body excesivo INVALID_PAYLOAD, sin truncamiento silencioso o maxItems inventado.

## 7. Resiliencia y alternativas
Sin caché/retry/circuit breaker por defecto: fixtures repetidos podrían favorecer artificialmente métricas; retry amplifica carga; breaker compartido puede afectar rutas sanas. Solo añadir con hipótesis y medidas.
No esperar5–60s por recomendaciones secundarias;800ms es baseline de resolución, no límite real de entrega. Elegir valores más grandes para completar mocks lentos no es mejorar negocio demostrado.
Primera petición fría observada504/2763ms, siguientes502/63,6,5ms sin catálogo: smoke tests, no benchmark ni causa demostrada. Warmup existe como alternativa, no aplicado sin investigación.
Carreras de test generan onErrorDropped de error controlado tras cancelación; permisos finales0 en ejecuciones comprobadas. No hook global para silenciarlo ni garantía de ausencia de toda carrera.

## 8. Verificación y límites
Pruebas por paquete, reloj virtual y HTTP real local; orden, snapshot, errores, tipos, body fragmentado/excesivo, cancelación esperando pool/leyendo body y recuperación. Estado final/conteo en tasks.md, no congelar aquí un número obsoleto.
Caso de body inicial falló por codecs del ClientResponse del doble, no defecto de producción: se corrigió harness y pasó sin cambio al cliente. No llamar ese fallo TDD productivo.
Referencias técnicas conceptuales: Javadoc local de Reactor y Netty, javap de JAR resueltos y sondeo ejecutable en compatibility.md. Métodos verificados contra versiones elegidas, no imports antiguos copiados.
Simulado/k6 y su diagrama siguen pendientes por imágenes y verificación real. Pruebas sintéticas no certifican esos componentes. Contrato YAML original conservado; extensiones aprobadas documentadas en api.md, alineación formal pendiente.
