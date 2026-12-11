# Frontend · IA Runway

Aplicación Angular que presenta dos ediciones, Tecnología y Negocio. Las fichas se pueden filtrar por categoría y consultar en un panel de detalle. Los datos se incluyen en el frontend.

## Arrancar

Desde este directorio, con Docker y Docker Compose:

```bash
docker compose up --build
```

Abre <http://localhost:4200/>. Las ediciones están en `/#/tecnologia` y `/#/negocio`. Para detener el contenedor, ejecuta `docker compose down`.

## Desarrollo y pruebas

Con Node.js 22.12 o posterior dentro de la serie 22 y Chrome para las pruebas:

```bash
npm ci
npm start
npm test -- --watch=false --browsers=ChromeHeadless --code-coverage
npm run build
```
