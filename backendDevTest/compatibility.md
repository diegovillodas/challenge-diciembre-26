# Compatibilidad y entorno: estado vigente

## 1. Combinación verificada
| Componente | Versión / ubicación |
|---|---|
| Java del proyecto | Oracle25.0.3, C:/Program Files/Java/jdk-25.0.3 |
| Maven del proyecto | 3.9.16, Downloads/backendDevTest-tools/apache-maven-3.9.16 |
| Spring Boot / Framework | 4.0.6 / 7.0.7 |
| Reactor Core y Test | 3.8.5 |
| Reactor Netty HTTP y Core | 1.3.5 |
| Netty | 4.2.12.Final |
BOM Boot y Reactor locales determinaron combinación, no latest. Maven3.9.16 extraído del ZIP ya disponible; variables Java/Maven solo del proceso. Configuración global no alterada.
Maven3.0.5 del PATH usaba JAVA_HOME Java11; Java25 del PATH no lo cambiaba. Se comprobó mvn-version también con25, pero el proyecto usa Maven aislado3.9.16. No ejecutar el proyecto con herramientas globales antiguas por asumir compatibilidad.

## 2. Resolución y construcción
Caché Maven configurada:C:/java/maven/.m2/repository, no la caché de usuario por defecto. Settings aislado:backendDevTest-tools/settings-internal.xml, mirrorOf=* hacia el mismo Artifactory HTTPS interno verificado; sin fallback público, TLS desactivado o credenciales impresas.
Sondeo externo probe/pom.xml:66 entradas de classpath resueltas online, archivos presentes y repetición offline idéntica. Logs:probe/resolve.stdout.log y classpath-offline.txt.
Proyecto implementado: test/package offline ejecutados satisfactoriamente con plugins y dependencias resueltos del origen interno. Resultado final vigente:tasks.md y logs externos; no declarar cobertura exhaustiva o benchmark por BUILD SUCCESS.

## 3. Verificaciones técnicas
javap verificó Flux.flatMap/scan/takeUntilOther/last; WebClient; ConnectionProvider y parámetros de cola/conexiones/idle/lifetime; HttpClient.responseTimeout y recursos.
ReactorResourceFactory de Spring7 está en org.springframework.http.client, no en paquete reactive o Boot supuesto inicialmente. Clase encontrada mediante inspección JAR; import equivocado no se mantuvo.
Sondeo Java25 compilado y ejecutado exit0: orden y snapshot parcial con reloj virtual, cancelación; HTTP local, conexión reutilizada, timeout de lectura y recuperación. Proyecto añade tests de negocio/transporte; no sustituye Simulado.
Bytecode WebClient major61 comprobado: no cargable con Java11 efectivo inicial. ReactorCore major52. Esto no implica que toda la combinación Boot pueda ejecutarse con Java17; el runtime seleccionado y probado es25.

## 4. Docker y bloqueos externos
Docker CLI/motor29.4.0 y Compose5.1.2 comprobados; Docker Desktop existente iniciado, contexto desktop-linux. Las cuatro imágenes originales no estaban disponibles.
Pull autorizado exclusivamente de influxdb:1.8.2, grafana/grafana:8.1.2, ldabiralai/simulado:latest y loadimpact/k6:0.28.0 terminó con403 del CDN/registro. Imágenes de Simulado/k6 siguen ausentes en comprobaciones posteriores.
No se eludió rechazo con proxy, TLS o registry alternativo. Para T-03/T-12 se requieren imágenes aprobadas o acceso autorizado al registro correspondiente. No repetir pull sin cambio justificado ni simular resultados del motor.
Diagrama assets/diagram.jpg inventariado y no visualizado. Grafana/Influx/k6 reales no ejecutados; no afirmar dashboards o carga disponibles.

## 5. Recursos, logs y límites
Soporte externo en Downloads/backendDevTest-tools:Maven aislado, settings, probe Java/POM, classpaths, logs y PID de procesos de prueba. La caché configurada recibió dependencias del origen autorizado.
Logs Docker pueden contener URLs firmadas; no versionarlos o reproducirlos. Los informes Markdown solo registran resultados necesarios.
Java25 emitió advertencia de acceso nativo Netty; arranque manual previo usó --enable-native-access=ALL-UNNAMED exclusivamente en ese proceso. No desactivar globalmente seguridad.
Errores de harness corregidos: comillas CMD, argumentos -D fragmentados, verifyComplete después de expectError, codecs del ClientResponse en prueba de body. No confundir esos fallos con incompatibilidad de producción o ciclo TDD válido.
Observaciones abiertas: primera petición fría504/2763ms y onErrorDropped de carreras controladas. No se probó causa del arranque ni rendimiento de200VUs; ver performance.md y tasks.md.
JAR y tests se generan bajo target ignorado por Git; la aplicación no se deja permanentemente arrancada. Sin commits/push automáticos.
