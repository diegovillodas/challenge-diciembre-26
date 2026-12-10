# Tareas y verificación: estado consolidado

## 1. Estado de entrega
Aplicación implementada, estructura main/test alineada y documentación vigente. Última ejecución: Maven3.9.16 aislado, Java25.0.3, package offline BUILD SUCCESS;48 pruebas,0 fallos,0 errores. Log externo:backendDevTest-tools/mixed-traffic-package.log.
Artefacto:target/similar-products-1.0.0-SNAPSHOT.jar. No aplicación permanentemente iniciada, commits o push automáticos. Los archivos nuevos siguen sin versionar; git diff sobre archivos originales no muestra modificaciones.
Este tablero sustituye el historial acumulativo anterior. Decisiones canónicas en constitution.md; contratos en api.md; trazabilidad spec.md; arquitectura design.md; medidas y límites performance.md; entorno compatibility.md. No interpretar consolidación como cierre de bloqueos externos.

## 2. Tablero vigente
| Tarea | Estado | Entregable / condición restante |
|---|---|---|
| T-01 Semántica y errores | COMPLETADA | Recomendaciones útiles parciales, IDs, origen excepcional, prioridad y mensajes; decisiones D-01/D-02/D-03/D-05/D-10. |
| T-02 Compatibilidad | COMPLETADA | Java25/Maven aislado/BOM consistente, resolución online-offline, sondeo compilado y proyecto empaquetado. |
| T-03 Simulado | BLOQUEADA | Imágenes originales rechazadas403; verificar motor/defaults/delay/métodos/rutas y diagrama cuando disponible. |
| T-04 Capacidad y tiempos | DECIDIDA como baseline | R256/C3/P128/Q128 y tiempos/body configurados; objetivos D-06 aplazados hasta medir. |
| T-05 Hexágono y dominio | COMPLETADA | Un módulo, valores puros, puertos separados y tests. |
| T-06 Clientes y pool | IMPLEMENTADA Y PROBADA | Dos clientes, un WebClient/pool; validación JSON/cuerpo/errores y cancelación. |
| T-07 Orquestación | IMPLEMENTADA Y PROBADA | Orden indexado, snapshot parcial y presupuesto compartido; pruebas de negocio. |
| T-08 Admisión/deadline | IMPLEMENTADA Y PROBADA | CAS, cleanup idempotente, concurrencia y100 carreras verificadas; sin garantía exhaustiva. |
| T-09 REST | IMPLEMENTADA Y PROBADA | Controlador, advice/DTO separados; array/header y errores constantes. |
| T-10 Contrato/orquestación | COBERTURA AMPLIADA | Matriz A-01–A-10 en spec.md; pruebas de errores internos y body. Fixture real A-05 pendiente de T-03. |
| T-11 Recursos/carga | PARCIAL | Cancelación, recuperación y métricas reales de pool2/cola2 con ambos clientes verificadas; pendientes arranque frío, connect-timeout TCP y medidas a escala baseline. |
| T-12 k6 | BLOQUEADA | Ejecutar cinco escenarios intactos tras T-03 y completar medición; no sustituir motor o carga. |

## 3. Verificación existente
Pruebas unitarias por paquete productivo. Integración completa en raíz del contexto; arquitectura en paquete transversal. No directorios vacíos o duplicados antiguos necesarios.
- Dominio: identidad opaca, decimal exacto, disponibilidad y campos obligatorios.
- Clientes: tipos estrictos, entero exacto, deduplicación, URI escapada, ID coincidente, JSON inválido/vacío y errores por operación.
- Servicio: finalización desordenada, parcialidad, todos404 frente a fallo total, presupuesto compartido, origen discordante/excepcional y cancelación.
- Admisión:64 suscriptores conR8,8 admitidos/56 rechazados;100 carreras error/cancelación con contador final0. No es benchmark200VUs.
- REST/integración: array sin envelope, header partial, mensajes constantes; Spring Boot real y HTTP controlado local.
- Body/transporte: fragmentación, exceso INVALID_PAYLOAD, timeout de llamada, cancelación esperando conexión/leyendo body, timeout de lectura y siguiente solicitud correcta.

## 4. Método y desviaciones
Corrección del origen fue TDD real: OriginConfirmationTest rojo por UPSTREAM en detalle discordante, validación mínima y verde. Otros casos ya cumplidos son cobertura adicional, no rojo artificial. Refactorizar paquetes no es TDD retrospectivo.
Prueba de body inicial falló por el doble ClientResponse con codecs por defecto, no por cliente defectuoso; se corrigió el harness para compartir ExchangeStrategies limitadas. Producción no modificada en esa corrección.
La separación de test mixto creó un método adicional sin nueva cobertura; suite pasó40 a41 entonces, y ahora47 con6 casos adicionales. No confundir número de pruebas con cobertura exhaustiva.
Errores esperados de lectura y excepciones internas controladas aparecen en logs; no son fallos de assertions. Carreras pueden emitir onErrorDropped posterior a cancelación; no se silencian con hooks globales.

## 5. Pendientes que no pueden declararse terminados
1. T-11: aislar arranque frío observado504/2763ms; siguientes502/63,6,5ms no prueban causa o desempeño bajo carga. Evaluar warmup con comparación controlada, no aplicarlo y declarar mejora sin medidas.
2. T-11: connect-timeout TCP real distinguido de rechazo inmediato y medición a escala baseline. Tráfico mixto local pool2/cola2 ya medido:2 conexiones adquiridas/asignadas,2 pendientes,2 rechazos y recuperación a0 adquiridas/pendientes. No extrapolar a200VUs.
3. Evaluar observabilidad de señales tardías onErrorDropped sin ocultar fallos inesperados.
4. T-03: proporcionar imágenes aprobadas o acceso autorizado al registro; comprobar unidad/defaults, métodos, rutas y digests; visualizar diagrama.
5. T-12/D-06: ejecutar k6 real y reportar status, parciales, recomendaciones útiles, iteraciones y percentiles medidos; cerrar objetivos solo con evidencia.
6. Alinear formalmente similarProducts.yaml con extensiones aprobadas si se autoriza modificar ese contrato. Actualmente se conserva original; api.md documenta diferencias implementadas.
7. Versionar entrega cuando se solicite: git add/commit no ejecutados. No son necesarios para continuar pruebas locales.

## 6. Orden y límites
Completar mediciones locales T-11; retomar T-03 en cuanto el recurso externo esté disponible y luego T-12. T-10 tiene cobertura sintética identificada, sin certificar fixtures reales. No afirmar terminado todo el proyecto por build verde.
Sin cambio de semántica, baseline, YAML, fixtures o k6 durante la consolidación. Documentos describen un estado vigente; logs externos mantienen evidencia histórica.


## Última comprobación de tráfico mixto
Prueba nueva:src/test/java/com/dalogax/similarproducts/infrastructure/adapter/out/http/CatalogMixedTrafficTest.java. Se escribió primero y pasó sin modificar producción; cobertura adicional, no ciclo rojo ficticio.
Medición ConnectionPoolMetrics solo en test, sin exportador/dependencias nuevas: acquired2/allocated2/pending2, overflow CAPACITY2, después acquired0/pending0 y solicitud válida. Dos clientes comparten un WebClient/pool.
Verificación individual y package offline completo correctos;48 pruebas sin fallos/errores. Evidencia:mixed-traffic.log y mixed-traffic-package.log. performance.md registra alcance y alternativa de instrumentación.
Producción, baseline, contratos YAML, mocks y k6 intactos. No benchmark e-commerce ni carga200VUs. Recursos locales del test cerrados; sin aplicación permanente, descargas o commits.
