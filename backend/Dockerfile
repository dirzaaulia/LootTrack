FROM node:24.19.0-alpine AS dependencies
WORKDIR /app/backend
COPY backend/package.json backend/package-lock.json ./
RUN npm ci --omit=dev --ignore-scripts

FROM node:24.19.0-alpine
ENV NODE_ENV=production NODE_OPTIONS=--max-old-space-size=320
WORKDIR /app/backend
COPY --from=dependencies /app/backend/node_modules ./node_modules
COPY backend/package.json ./
COPY backend/src ./src
COPY backend/migrations ./migrations
USER node
EXPOSE 8088
CMD ["node", "src/main.ts"]
