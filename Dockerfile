FROM node:22-bookworm-slim AS frontend
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci
RUN npx build-frontend

FROM eclipse-temurin:21-jdk AS backend
WORKDIR /app
COPY . .
RUN rm -rf src/main/resources/static
COPY --from=frontend /app/src/main/resources/static ./src/main/resources/static
RUN ./gradlew --no-daemon bootJar

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=backend /app/build/libs/*-SNAPSHOT.jar app.jar
USER 10001
EXPOSE 10000
ENTRYPOINT ["java", "-jar", "app.jar"]
