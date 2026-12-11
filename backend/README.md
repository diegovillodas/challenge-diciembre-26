# Backend · Productos similares

API Spring Boot que devuelve los detalles de los productos similares, en el orden que indica el catálogo. Docker Compose arranca la aplicación y un catálogo simulado con los datos del ejercicio.

## Arrancar

Desde este directorio, con Docker y Docker Compose:

```bash
docker compose up --build
```

La API queda en `http://localhost:5000`. Puedes comprobarla en otra terminal:

```bash
curl -i http://localhost:5000/product/1/similar
```

El caso anterior devuelve los productos `2`, `3` y `4` en ese orden. Si alguno de los candidatos falla, la API devuelve los detalles válidos que haya conseguido a tiempo e indica la parcialidad con `X-Recommendations-Partial`. Un producto de origen inexistente devuelve `404`.

## Pruebas

Con Java 25 y Maven:

```bash
mvn clean verify
```

Para levantar el entorno de carga junto al backend y ejecutar los cinco escenarios del ejercicio:

```bash
docker compose -f compose.yaml -f compose.carga.yaml up -d --build --wait backend influxdb grafana
docker compose -f compose.yaml -f compose.carga.yaml run --rm k6 run /scripts/test.js
```

El panel de Grafana está en <http://localhost:3000/d/Le2Ku9NMk/k6-performance-test>. Para detener el entorno de carga, ejecuta `docker compose -f compose.yaml -f compose.carga.yaml down`.

El [contrato OpenAPI](similarProducts.yaml), el [contrato del catálogo](existingApis.yaml) y el [resumen de validación](VALIDACION.md) acompañan a la entrega.
