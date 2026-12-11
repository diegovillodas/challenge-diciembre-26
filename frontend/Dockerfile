FROM node:22-alpine AS build
WORKDIR /workspace
COPY package.json package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY angular.json tsconfig.json tsconfig.app.json ./
COPY public ./public
COPY src ./src
RUN npm run build

FROM nginx:1.28-alpine
COPY --from=build /workspace/dist/ia-runway/browser/ /usr/share/nginx/html/
EXPOSE 80
