# Rendimiento y resiliencia: estado consolidado

## 1. Alcance de la evidencia
El ejercicio evalúa rendimiento y resiliencia (readme.md:32–33). Implementación y pruebas locales ejecutadas; k6/Simulado no ejecutados porque sus imágenes siguen bloqueadas por403. Resultados finales de build/tests:tasks.md; no son benchmark e-commerce.
D-04 resuelta como baseline experimental. D-06 aplazada: no existen umbrales originales en shared/k6/test.js:4–46; no convertir800ms en latencia garantizada o criterio de aprobación inventado.

## 2. Baseline de implementación
Valores de src/main/resources/application.properties: R256 admisiones, C3 detalles concurrentes, P128 conexiones HTTP/1.1, Q128 adquisiciones pendientes. acquire75ms/connect200ms/read600ms/call650ms/total800ms; body256KiB, idle30s/life5min.
Propiedades configurables, validadas positivas al arrancar. Un pool/WebClient para las dos capacidades; sin cola de entrada, retry, caché o breaker iniciales. Presupuesto monotónico compartido no se reinicia.
Objetivo de negocio: conservar recomendaciones válidas y oportunas sin esperar segundos por todos los candidatos. Si delay del motor es ms, slow podría conservar únicamente su candidato rápido y verySlow podría terminar504 sin resultados. Es predicción condicional, no resultado real del fixture.

## 3. Escenarios k6 originales
Todos constant-vus,200VUs,10s; GET y sleep0.5 por iteración. Host fijo http://host.docker.internal:5000. Fuente:shared/k6/test.js:4–73.
| Escenario | Inicio explícito | GracefulStop | Origen y candidatos |
|---|---|---|---|
| normal | No declarado | 0s | 1 ->2,3,4; detalle3 delay100 |
| notFound | 10s | 0s | 4 ->1,2,5; candidato5 status404 |
| error | 20s | 0s | 5 ->1,2,6; candidato6 status500 |
| slow | 30s | 10s | 2 ->3,100,1000; delays100,1000,5000 |
| verySlow | 50s | 30s | 3 ->100,1000,10000; delays1000,5000,50000 |
Fixtures:shared/simulado/mocks.json:3–24,41,49–74. Unidad delay/defaults no verificados. Nombres de escenarios no determinan status público. notFound/error:200 parcial si los candidatos1/2 son válidos y oportunos; no validar origen preventivamente.
INFERENCIA: concurrencia fija no fija RPS. Ventanas previstas0–10,10–20,20–30,30–40,50–60s y margen final hasta90s, sujetas a versión real. Paradas0s pueden interrumpir iteraciones; distinguirlas de fallo de aplicación.
Estimación opcional si delay=ms, sin colas/errores y similarids despreciable: resolución secuencial/concurrente de candidatos origen1 ~0.1/0.1s, origen2 ~6.1/5s, origen3 ~56/50s. No incluyen red/CPU y no predicen respuesta parcial bajo baseline800ms.

## 4. Infraestructura y observabilidad
Compose original: influxdb1.8.2:8086, Grafana8.1.2:3000, Simulado latest:3001, k6 0.28.0:6565. Fuente:docker-compose.yaml:3–35. No servicio yourApp o healthchecks declarados. Grafana anónimo Admin:entorno académico local, exposición efectiva no certificada.
Grafana provisiona myinfluxdb/basek6; dashboard cuenta http_reqs por escenario/status, muestra media http_req_duration y vus. Fuentes:shared/grafana/datasources/datasource.yml y dashboards/performance-test-dasboard.json. Sin paneles de percentiles; refreshfalse. Consulta residual del panel vus requiere comprobación efectiva.
Docker Desktop y motor29.4.0 verificados; descarga de imágenes originales falló403. No se cambió registro/proxy ni TLS. Se requiere imagen aprobada o acceso corporativo autorizado; no repetir pull sin cambio justificado.

## 5. Verificaciones locales realizadas
- Reloj virtual: orden de relevancia, rápidos detrás de lento recuperables, presupuesto de IDs/origen compartido, sin válidos TIMEOUT.
- HTTP local real: Spring Boot completo, candidatos404/500 parciales, origen excepcional, pool compartido y recuperación.
- Recursos: pool1/cola1 saturado, cancelación, recuperación;64 suscriptores conR8,8 admitidos/56 rechazados;100 carreras error/cancelación contador final0.
- Body: fragmentado válido, exceso clasificado INVALID_PAYLOAD y timeout de llamada cancela intercambio; cancelación leyendo cuerpo y esperando pool, lectura vencida y solicitud posterior válida.
Son pruebas controladas con tamaños/configuraciones propios. No prueban throughput200VUs, equidad absoluta, memoria global o todos los fallos de red. Suscripción no equivale a conexión.
Primera petición del JAR frío sin catálogo:504 en2763ms; siguientes502 en63/6/5ms. No se aisló la causa. Warmup es alternativa técnica disponible, no optimización aplicada o medida. Mantener arranque frío como pendiente antes de aprobar objetivo temporal.
Carreras produjeron onErrorDropped de error controlado tras cancelación; no fuga de permisos observada, sin hook global de ocultación. Queda evaluar observabilidad de señales tardías.

## 6. Evaluación por completar
Retomar T-03 antes de T-12: comprobar motor, imágenes/digests, rutas/defaults/delay. Ejecutar cinco escenarios intactos con revisión, herramientas, baseline y resultados registrados. No sustituir k6 original ni Simulado por un servidor local para declarar aprobación.
Reportar por escenario status, errores esperados/inesperados, iteraciones completas/interrumpidas, latencia y percentiles realmente obtenidos, parcialidad y cantidad de recomendaciones útiles. No deducir percentiles de una media ni considerar más200 una mejora comercial demostrada.
Pendientes locales: connect timeout TCP real distinguido de rechazo inmediato, medición a escala de baseline y arranque frío. El tráfico mixto con pool2/cola2 ya tiene medición controlada; no extrapolarlo a200VUs o pool128. Aprobar objetivos D-06 solo con evidencia y trade-offs.
Comandos del README se conservan como referencia, no prueba de ejecución: docker-compose up -d simulado influxdb grafana; docker-compose run --rm k6 run scripts/test.js. Diagrama todavía no visualizado.


## 7. Medición controlada de tráfico mixto
CatalogMixedTrafficTest utiliza los dos clientes con un único WebClient/pool HTTP local. Pool máximo2 y cola máxima2; dos detalles retenidos ocupan conexiones y dos solicitudes de IDs esperan.
Observado mediante ConnectionPoolMetrics: acquired=2, allocated=2, pending=2. Dos solicitudes adicionales rechazadas como CAPACITY. Tras liberar detalles: acquired=0, pending=0 y solicitud posterior de IDs satisfactoria.
La prueba pasó individualmente y otra vez en package completo:48 pruebas,0 fallos/errores. Logs externos:mixed-traffic.log y mixed-traffic-package.log. Producción y baseline no modificadas.
Alternativa elegida: registrar métricas del pool con MeterRegistrar solo dentro del test, sin añadir servidor/exportador o dependencia de observabilidad. Barreras controladas evitan esperar retardos arbitrarios; todos los recursos del test se cierran.
Son instantáneas de estados estabilizados y recuperación, no muestreo continuo, fairness o benchmark comercial. La prueba fue escrita primero y pasó con implementación existente; es cobertura adicional, no TDD con fallo artificial.
