# Contratos y políticas de API

## 1. Estado y autoridad
Base original:6486a1fcd0e3eb8bbc740a2368be2189632e603f. API implementada y probada localmente. Este documento separa contratos YAML originales de extensiones e-commerce aprobadas. Decisiones canónicas:constitution.md; ejecución/pendientes:tasks.md. D-04/D-08 resueltas; D-06 aplazada; motor/imágenes D-07/D-09 pendientes.

## 2. Contratos originales
Ambos YAML usan OpenAPI 3.0.0 e info.version 1.0.
| GET | Entrada | Respuestas documentadas | Fuente |
|---|---|---|---|
| localhost:3001/product/{productId}/similarids | String obligatorio en ruta. | 200 application/json: array de strings ordenado por similitud, minItems=0, uniqueItems=true. | `existingApis.yaml:1–25,48–55`. |
| localhost:3001/product/{productId} | String obligatorio en ruta. | 200 application/json ProductDetail; 404 Product Not found sin esquema de cuerpo. | `existingApis.yaml:26–45,56–74`. |
| localhost:5000/product/{productId}/similar | String obligatorio en ruta. | 200 application/json: array de ProductDetail ordenado, minItems=0, uniqueItems=true; 404 sin esquema de cuerpo. | `similarProducts.yaml:1–35`. |
productId no tiene patrón numérico, minLength o restricciones de espacios declarados. El ejemplo de similarids es un array ubicado dentro de items string (`existingApis.yaml:53–55`).
| ProductDetail | Tipo | Restricción |
|---|---|---|
| id | string | Obligatorio, minLength=1. |
| name | string | Obligatorio, minLength=1. |
| price | number | Obligatorio; sin moneda, mínimo o escala fijados. |
| availability | boolean | Obligatorio. |
Fuente: `existingApis.yaml:56–74`; `similarProducts.yaml:36–54`. Sin additionalProperties=false, envelope de éxito, marcador de parcialidad o esquema común de errores. No se añade filtrado por disponibilidad.

## 3. Semántica para quien consume recomendaciones
ACUERDO DE NEGOCIO: 200 significa recomendaciones válidas resueltas dentro del presupuesto, no lista exhaustiva ni acreditación del origen. Mantener el cuerpo array de ProductDetail y el orden relativo de similitud. No inventar productos ni filtrar availability=false. El consumidor puede mostrar los elementos recibidos; que el módulo no bloquee la ficha es intención de integración, no comportamiento frontend comprobado.

### Consulta normal y comprobación excepcional D-02
Consultar similarids primero, sin detalle preventivo del origen. similarids=[] válido produce 200 [] sin consultas de detalle.
Solo ante 404 de similarids, respuesta no documentada por existingApis.yaml, consultar detalle origen dentro del presupuesto restante: origen404 confirma404 público; origen válido con ID coincidente confirma fallo de similarids y produce502; otro fallo se clasifica D-05. No asumir respuesta del motor ni reiniciar deadline para confirmar inexistencia. Candidato404 nunca acredita origen inexistente.

## 4. Identidad e integración D-01/D-10
Conservar strings opacos; normalizar enteros JSON exactamente a strings decimales, sin redondeo, trimming ni rango artificial de long. No restringir productId público a números; escapar como segmento de ruta. Lista similarids con tipo inválido, número no entero o ID vacío produce502: no rescatar estructura corrupta.
Deduplicar IDs normalizados conservando primera posición y resolver cada candidato único una vez. Duplicado eliminado no implica parcialidad. Detalle con ID discordante, campos obligatorios ausentes o JSON/body inválido se clasifica como fallo individual, no se corrige. No añadir restricciones de precio/campos que no existen en los YAML.

## 5. Éxito completo o parcial D-03
Resolver candidatos con concurrencia limitada. Capturar resultados individuales válidos o fallidos y conservar posición original. Omitir candidatos404 o fallos esperados individuales de upstream/transporte/payload/timeout/capacidad.
| Situación | Respuesta | X-Recommendations-Partial |
|---|---|---|
| similarids válido y vacío | 200 [] | false |
| Todos los candidatos únicos válidos | 200 array completo ordenado | false |
| Algún válido y algún candidato omitido | 200 array de válidos en orden relativo | true |
| Todos los candidatos únicos responden404 | 200 [] | true |
| Cero válidos y existe fallo técnico o candidato pendiente al presupuesto | Error D-05, no [] | No aplica |
La implementación reúne resultados indexados antes de responder y conserva los ya completados al presupuesto; cancela pendientes sin prometer detener procesamiento remoto. No stream público ni206. Fallos internos inesperados abortan500, no se ocultan como degradación.
Cabecera X-Recommendations-Partial con valor literal true/false en todo200. Es extensión explícita sin cambiar array ni añadir envelope. Semántica/header requieren futura alineación autorizada del YAML; no asumir que frontend lee esa cabecera o configurar CORS sin necesidad comprobada.

## 6. Errores D-05 cuando no hay resultado útil
application/json con únicamente message y textos constantes; sin IDs, URLs o detalles internos. Estados500/502/503/504 y cuerpos son acuerdos nuevos, YAML intactos.
| Condición | Estado | message exacto |
|---|---|---|
| Origen inexistente confirmado excepcionalmente D-02 | 404 | Product not found |
| similarids inválido/fallido; o candidatos fallidos upstream/payload/transporte sin categoría prioritaria | 502 | Product information is temporarily unavailable |
| Admisión rechazada; o fallos de capacidad/pool sin timeout prioritario | 503 | Service is temporarily busy |
| Timeout upstream/deadline total sin resultado útil | 504 | Product information request timed out |
| Fallo interno inesperado | 500 | Unexpected service error |
Si varios candidatos fallan sin válidos: timeout/deadline prima sobre capacidad y esta sobre upstream. Un candidato404 no determina404 público. Con resultados válidos, fallos esperados individuales dan200 parcial. Fallo de similarids carece de resultados parciales aprovechables: aplicar su categoría sin consultar candidatos, salvo desambiguación D-02.
Body ausente no equivale a []; payload inválido. Body upstream limitado a256KiB; exceso de IDs invalida la operación, exceso de detalle es fallo individual. Baseline total800ms/llamada650ms, configurable; no garantía de latencia de entrega. Rutas/protocolo fuera del caso no acreditan inexistencia.

## 7. Fixtures y aceptación revisada
mocks.json abrevia shared/simulado/mocks.json. IDs numéricos en líneas3–24 se normalizan; defaults/delay del motor siguen D-07.
- A-05: fixture1, detalles2/3/4 válidos dentro del presupuesto: 200 ordenado, false; no consultar detalle1.
- A-06: fixture4, detalles1/2 válidos y5 con404: 200 con1/2, true.
- A-07: fixture5, detalles1/2 válidos y6 con500: 200 con1/2, true; no consultar detalle origen5.
- A-08: recuperar resultados terminados detrás de lento al presupuesto; válidos dan200 parcial, ninguno más timeout da504. Baseline configurada; ejecución real del motor pendiente D-07.
- A-09: similarids404 + origen404 da404; similarids404 + origen válido da502. Casos sintéticos no presentes, Pruebas sintéticas existentes en servicio/deadline; no fixture real del motor.
- A-10: deduplicar conservando primera posición; candidato inválido se omite; similarids inválido502; todos candidatos404 dan200 [] contrue; cero válidos y fallo técnico dan error.

## 8. Estado y límites
Estado consolidado: implementación, controlador/advice y clientes separados existentes. Pruebas locales verificadas; tasks.md conserva resultado final y pendientes. YAML, fixtures y k6 originales intactos. La alineación formal del YAML con header/errores/parcialidad no se realiza silenciosamente: api.md es el contrato adicional aprobado documentado.


## 9. Responsabilidades y verificación
SimilarProductsController invoca GetSimilarProductsUseCase y expone array DTO/cabecera; ApiExceptionHandler convierte causas de application/error a HTTP. No handlers dentro del controlador.
SimilarProductsClient obtiene/normaliza candidatos; ProductDetailsClient valida detalle e identidad; ambos comparten WebClient/pool. Body fragmentado/excesivo y timeout de llamada comprobados con pruebas; cancelación HTTP real y recuperación comprobadas con servidor local controlado.
La prueba interna de error verifica mensaje constante sin detalles técnicos. Los logs internos sí registran la excepción; no tratarlos como datos públicos ni subir logs con credenciales. No se certifica el consumidor frontend o CORS.
