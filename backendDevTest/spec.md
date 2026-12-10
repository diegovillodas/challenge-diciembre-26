# Especificación de backendDevTest

## 1. Estado y alcance
Base original: 6486a1fcd0e3eb8bbc740a2368be2189632e603f. Implementación y pruebas existentes; estado de ejecución vigente en tasks.md. Acuerdos de negocio/estructura y baseline resueltos en constitution.md. D-06 aplazada y D-07/D-09 parcialmente bloqueadas por imágenes; D-11 define el método de pruebas, no cobertura exhaustiva.
Objetivo: entregar detalles de productos similares mediante yourApp. Fuente: `readme.md:2–10`. Fuera del alcance obligatorio: producción, persistencia, autenticación añadida, nuevas APIs y rediseño de Test/Mocks. No se exige una técnica de concurrencia, caché o resiliencia concreta. Fuente: alcance de `readme.md:2–10,29–33`.

## 2. Requisitos funcionales verificables
| ID | Requisito / estado | Verificación | Fuente |
|---|---|---|---|
| RF-01 | CONFIRMADO: exponer GET /product/{productId}/similar; productId obligatorio de tipo string. | Petición de aceptación a la ruta documentada. No imponer patrón numérico sin D-01/D-05. | `similarProducts.yaml:8–16`. |
| RF-02 | CONFIRMADO: obtener detalles de los similares usando las operaciones existentes. | Con dependencias válidas y controladas, comparar IDs y detalles recibidos con la salida; no fijar número de llamadas ni secuencialidad. | `readme.md:2–4`; `existingApis.yaml:8–45`. |
| RF-03 | CONTRATO: 200 array JSON de ProductDetail. ACUERDO: recomendaciones resolubles, no exhaustivas, con cabecera X-Recommendations-Partial. | Todos válidos: false; alguno omitido: true; conservar esquema sin envelope. | `similarProducts.yaml:19–24,29–54`; D-03/api.md. |
| RF-04 | CONFIRMADO: conservar orden de similitud. | Una lista [A,B,C] debe producir detalles en ese orden aunque terminen en otro. | `existingApis.yaml:18,50`; `similarProducts.yaml:31`. |
| RF-05 | Admitir [] y elementos únicos; D-10 deduplica IDs normalizados por primera posición. | similarids=[]: 200 [], false; todos candidatos404: 200 [], true; cero válidos con fallo técnico: error, no []. | `similarProducts.yaml:32–35`; D-03/D-10. |
| RF-06 | CONFIRMADO: id/name string no vacíos, price number y availability boolean; todos obligatorios. | Validación de cada elemento. Sin inventar moneda, mínimo de precio o precisión. | `similarProducts.yaml:36–54`. |
| RF-07 | 404 contractual; sin consulta preventiva del origen. Solo ante similarids404 consultar origen excepcionalmente. | similarids404 y origen404: 404 público; origen válido: 502; otros fallos según api.md, sin reiniciar deadline. | `similarProducts.yaml:25–26`; D-02/D-05. |
| RF-08 | ACUERDO D-01: strings opacos y números JSON enteros normalizados exactamente a strings; rechazar otros tipos/conversión inexacta. | A-05/A-10; sin rango artificial de long, redondeo, trimming o regla pública de solo dígitos. | `existingApis.yaml:53–54`; `shared/simulado/mocks.json:3–4`; constitution.md D-01. |

## 3. Requisitos no funcionales y método de verificación
| ID | Requisito / estado | Evidencia de cumplimiento futura | Fuente |
|---|---|---|---|
| RNF-01 | CONFIRMADO: aplicación Spring Boot en puerto 5000. | Inspección de construcción/configuración y petición al puerto durante ejecución autorizada. | `readme.md:6`; `similarProducts.yaml:5–6`. |
| RNF-02 | CONFIRMADO: claridad y mantenibilidad son evaluadas. Rúbrica PROPUESTA académica. | Revisión razonada de responsabilidades, nombres y tratamiento de errores; no umbral automático ni arquitectura obligatoria. | `readme.md:29–31`; constitution.md C-05. |
| RNF-03 | CONFIRMADO: rendimiento evaluado; objetivo numérico PENDIENTE D-06. | Informe por escenario con carga efectiva, respuestas y latencia; sin declarar aprobado por falta de thresholds. | `readme.md:32`; `shared/k6/test.js:4–46`; performance.md. |
| RNF-04 | Resiliencia evaluada; políticas y baseline D-03/D-04/D-05 resueltas. | Pruebas de deadline, cancelación, pool y errores; medidas de carga pendientes. | `readme.md:33`; constitution.md; tests de aplicación/transporte. |
| RNF-05 | Respetar origen y configuración global del equipo. | Java25/Maven aislado; dependencias autorizadas solo desde Artifactory interno; no TLS desactivado o proyectos ajenos. | Instrucciones del usuario; constitution.md C-07. |
| RNF-06 | REGLA ACADÉMICA: resultados trazables y repetibles. | Registrar revisión, entorno, decisiones, datos de carga, medidas y límites. No exige infraestructura nueva. | Petición de excelencia académica; constitution.md C-08. |

## 4. Escenarios de aceptación
Casos de aceptación vigentes; pruebas con dobles/HTTP local verifican el comportamiento implementado, no defaults o tiempos reales de Simulado. Fixtures originales intactos.
| ID | Dado / cuando | Resultado esperado y estado | Trazabilidad |
|---|---|---|---|
| A-01 | similarids válido [A,B,C] y detalles válidos dentro del presupuesto. | 200 JSON con A,B,C y X-Recommendations-Partial=false. No consultar origen preventivamente. | RF-01 a RF-04/RF-06; D-02/D-03. |
| A-02 | Detalles de A-01 terminan C,A,B. | 200 con A,B,C. Si A sigue pendiente al presupuesto y B/C terminaron, recuperar B,C en orden y cabecera true. | RF-04/D-03; diseño de resultados indexados. |
| A-03 | similarids devuelve [] válido. | 200 [], cabecera false, ninguna consulta de detalle. Body ausente no equivale a []. Caso sintético. | RF-05/D-02/D-03. |
| A-04 | Un detalle válido tiene availability=false. | CERRADO en camino satisfactorio: conservar el detalle y false, sin filtro adicional no acordado. | RF-02/RF-06; `similarProducts.yaml:48–54`; mocks `39,61`. |
| A-05 | Fixture1 con IDs numéricos2/3/4; todos detalles válidos antes del presupuesto. | 200 Dress, Blazer, Boots en orden y valores intactos; cabecera false. Sin detalle origen1. Defaults reales D-07 pendientes. | RF-03/RF-04/RF-06/RF-08; mocks. |
| A-06 | Fixture4: detalles1/2 válidos, candidato5 devuelve404. | 200 con detalles1/2, cabecera true; 404 de candidato no acredita origen inexistente. | D-02/D-03/D-05. |
| A-07 | Fixture5: detalles1/2 válidos, candidato6 devuelve500. | 200 con detalles1/2, cabecera true; no consultar detalle origen5. | D-02/D-03/D-05; mocks. |
| A-08 | Candidatos rápidos y lentos; presupuesto de resolución vence. | Recuperar completados por índice: 200 parcial si hay válidos; 504 si ninguno y timeout. Cancelar pendientes. Baseline800ms configurada; motor real D-07 pendiente. | D-03/D-04/D-05; pruebas de servicio/deadline. |
| A-09 | similarids404, consulta excepcional de origen. | Origen404: 404 Product not found; origen válido/ID coincidente: 502; timeout: 504. Sin consulta preventiva o reinicio de deadline. Casos sintéticos. | RF-07/D-02/D-05. |
| A-10 | Duplicados, payload inválido, fallos de candidatos y ausencia de válidos. | Deduplicar por primera posición. Candidato inválido se omite: con válidos 200 true; todos404: 200 [] true; cero válidos y técnico: error. similarids inválido502. Fallo interno500. | D-01/D-03/D-05/D-10; api.md. |

## 5. Política de error y cierre
api.md documenta el contrato implementado completo/parcial y errores. Cabecera/cuerpos adicionales son acuerdos del ejercicio; similarProducts.yaml conserva el contrato original y su alineación formal sigue pendiente. D-04 resuelta como baseline, no SLO; D-06 aplazada. Sin válidos: timeout > capacidad > upstream.
Cierre académico: verificar RF y RNF con evidencias, registrar no ejecutados y decisiones aplazadas; no declarar excelencia solo por ejecutar k6, que no contiene checks funcionales (`shared/k6/test.js:1–73`).

## 6. Límites
Diagrama inventariado, no visualizado. Docker funciona; las imágenes del ejercicio siguen ausentes tras403. Implementación y pruebas locales ejecutadas; Simulado y k6 no ejecutados. Medidas e-commerce bajo carga y causa de arranque frío siguen pendientes.


## 7. Trazabilidad de pruebas actuales
| Aceptación | Pruebas bajo src/test/java/com/dalogax/similarproducts |
|---|---|
| A-01/A-02 | application/service/GetSimilarProductsServiceTest, CandidateLifecycleTest; FullHttpIntegrationTest; infrastructure/adapter/in/rest/SimilarProductsControllerTest. |
| A-03/A-04 | GetSimilarProductsServiceTest; domain/ProductDetailTest; SimilarProductsControllerTest. |
| A-05 | infrastructure/adapter/out/http/SimilarProductsClientTest y ProductDetailsClientTest validan adaptación; fixture exacto en Simulado pendiente. |
| A-06/A-07 | FullHttpIntegrationTest y GetSimilarProductsServiceTest: válidos conservados ante candidato404/500. |
| A-08 | RecommendationDeadlineTest, CandidateLifecycleTest y FullHttpIntegrationTest; sin resultados timeout y snapshot parcial. |
| A-09 | OriginConfirmationTest y GetSimilarProductsServiceTest: origen discordante, válido o404; presupuesto compartido en RecommendationDeadlineTest. |
| A-10 | Tests de clientes, ProductDetailsBodyTest y SimilarProductsControllerTest; inválidos, exceso de body, deduplicación y error interno. |
Esta matriz identifica cobertura existente, no certifica cada combinación de errores o carga. Tests de transporte complementarios: ProductDetailsClientPoolIntegrationTest y ProductDetailsCancellationTest; admisión global en AdmissionConcurrencyTest.
