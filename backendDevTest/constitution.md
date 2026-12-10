# Constitución de backendDevTest

## 1. Propósito y autoridad
Ejercicio académico de recomendaciones e-commerce, no plataforma de producción. Base original: commit 6486a1fcd0e3eb8bbc740a2368be2189632e603f (2022-08-09). Este documento consolida las decisiones vigentes y sustituye las resoluciones anteriores incompatibles.
HECHOS del ejercicio: readme.md:2–10 exige yourApp Spring Boot, puerto5000 y detalles de similares; readme.md:29–33 evalúa claridad, rendimiento y resiliencia. Interfaces originales: existingApis.yaml y similarProducts.yaml. Fixtures/carga: shared/simulado/mocks.json y shared/k6/test.js.
ACUERDOS adicionales: arquitectura hexagonal simplificada, DDD pragmático, TDD para nuevos cambios y semántica de recomendaciones parciales delegada por el usuario. No presentarlos como requisitos históricos. Estado de ejecución y pendientes: tasks.md; evidencias técnicas: compatibility.md.

## 2. Principios vinculantes
C-01 Alcance: implementar solo yourApp; no reemplazar Test/Mocks para fingir verificación.
C-02 Corrección útil: preservar identidad, esquema y relevancia; no inventar productos o filtrar availability=false sin una regla acordada.
C-03 Rendimiento honesto: distinguir configuración experimental, estimación y medida. No inventar SLO, throughput o percentiles. Un200 no demuestra utilidad.
C-04 Fallos explícitos: no confundir ausencia de candidatos con fallo técnico total ni candidato404 con origen inexistente. Parcialidad sigue D-03.
C-05 Simplicidad: un módulo, dominio puro y capacidades separadas; sin agregados ficticios, persistencia, caché, retry o circuit breaker por defecto.
C-06 Evidencia: configuración del motor no prueba unidad delay/defaults; dobles locales no certifican Simulado.
C-07 Entorno: usar Java25 y Maven aislado; no cambios globales, otros proyectos, repositorios alternativos o TLS desactivado. Desbloqueo autorizado de dependencias únicamente mediante origen interno comprobado.
C-08 Reproducibilidad: registrar herramientas, decisiones, comandos/resultados y no ejecutados; no versionar logs con datos técnicos sensibles.
C-09 TDD: prueba primero, fallo por causa esperada, implementación mínima y regresión. Si ya pasa, es cobertura adicional, no fabricar rojo. Movimientos de paquetes no son TDD retrospectivo.
C-10 Tandas: separar lectura de cambios; modificar como máximo un archivo lógico por turno y acotar salidas/tiempos.

## 3. Decisiones canónicas vigentes
D-01 RESUELTA: IDs públicos y strings upstream opacos, sin trimming/regla numérica. Normalizar números JSON de valor entero a decimal exacto sin redondeo/rango artificial de long. Tipo inválido, fracción o candidato vacío invalidan similarids:502.
D-02 RESUELTA: similarids primero, sin validar origen preventivamente. Solo su404 activa detalle origen dentro del mismo presupuesto: origen404 confirma404 público; origen válido/ID coincidente produce502 porque similarids falló; origen discordante/payload inválido502, timeout504. similarids=[] no acredita inexistencia.
D-03 RESUELTA:200 significa recomendaciones válidas resueltas, no lista exhaustiva. Conservar válidos ordenados; omitir fallos esperados individuales. Algún válido:200 parcial si falta candidato; todos candidatos404:200 []; cero válidos y fallo técnico/pendiente:error. similarids vacío legítimo:200 []. Fallo interno inesperado aborta500.
Cabecera X-Recommendations-Partial literal true/false en todo200: true ante omisión por404/error/timeout/cancelación; false si todos candidatos únicos válidos o IDs[]. Mantener cuerpo array, no206/envelope. Cabecera/semántica son extensiones documentadas; YAML original no se altera en esta consolidación.
D-10 RESUELTA: deduplicar IDs normalizados por primera posición; cada candidato único una vez. Eliminar duplicado no implica parcialidad. ID discordante o detalle inválido:fallo individual, no corregir identidad. Price number sin moneda/mínimo/escala impuesta; campos adicionales permitidos.
D-05 RESUELTA: errores application/json con únicamente message constante. Sin resultados útiles: timeout/deadline prima sobre capacidad y esta sobre upstream. Fallo interno500 tiene tratamiento independiente.
| Estado | Causa | message exacto |
|---|---|---|
| 404 | Origen inexistente confirmado excepcionalmente | Product not found |
| 502 | Upstream/payload/transporte fallidos | Product information is temporarily unavailable |
| 503 | Admisión rechazada o capacidad/pool | Service is temporarily busy |
| 504 | Timeout upstream/deadline sin resultado útil | Product information request timed out |
| 500 | Fallo interno inesperado | Unexpected service error |
Con válidos, fallos esperados de candidatos dan200 parcial, no error global. Fallo de similarids no ofrece resultados parciales. Cancelación del consumidor no produce fallback. Estados/cuerpos adicionales no son contenido histórico del contrato YAML.

## 4. D-04: baseline experimental resuelta
| Parámetro | Valor |
|---|---|
| R admisiones activas por instancia | 256 |
| C detalles concurrentes por petición | 3 |
| P conexiones por origen HTTP/1.1 | 128 |
| Q adquisiciones pendientes | 128 |
| Adquisición / conexión | 75ms / 200ms |
| Lectura / llamada / total resolución | 600ms / 650ms / 800ms |
| Idle / vida conexión | 30s / 5min |
| Body upstream máximo por respuesta | 256KiB |
Deadline monotónico desde admisión, sin reinicio; cada llamada respeta tiempo restante. Al corte, recuperar válidos completados por índice y cancelar pendientes; no timeout exterior que pierda snapshot. Presupuesto no garantiza duración de inicialización, serialización o entrega al cliente.
Límites de body son técnicos, no maxItems ni autorización de truncamiento. Exceso en IDs502; exceso de detalle fallo individual. No cola ilimitada, suscripciones manuales o block en el flujo productivo.
Alternativas descartadas: esperar5–60s por recomendaciones secundarias; C/Q ilimitadas; caché/reintentos que favorezcan artificialmente IDs repetidos de k6. Pool128 y800ms no son óptimos demostrados. Revisión posterior requiere evidencia.

## 5. Tecnología y pendientes
D-08 RESUELTA: Java25.0.3, Maven3.9.16 aislado, Boot4.0.6, Framework7.0.7, Reactor Core/Test3.8.5, Reactor Netty1.3.5, Netty4.2.12.Final. Resolución interna online/offline y sondeo ejecutable comprobados; build del proyecto verificado.
D-11 RESUELTA como método: pruebas unitarias por paquete productivo, reloj virtual para lógica y HTTP local para transporte; integración transversal/arquitectura como excepciones explícitas. No implica cobertura exhaustiva o benchmark.
D-06 APLAZADA: objetivos cuantitativos pendientes de medidas, no convertir baseline en SLO.
D-07/D-09 BLOQUEADAS PARCIALMENTE: Docker funciona, imágenes originales rechazadas403; no comprobaron unidad delay/defaults ni k6 real. No eludir seguridad o usar motor sustituto. Diagrama inventariado, no visualizado.
Arranque frío previamente504/2763ms y señales tardías onErrorDropped en carreras siguen como observaciones abiertas; no silenciarlas ni declarar optimización no probada. Documentos describen estado actual; logs externos conservan evidencia histórica.
