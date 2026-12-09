FROM node:22-alpine
RUN apk add --no-cache fontconfig font-dejavu \
    && fc-cache -f
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci --omit=dev
COPY src src
ENV DATA_DIR=/data
EXPOSE 8080
CMD ["node", "src/server.js"]
