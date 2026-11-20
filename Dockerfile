FROM node:24-alpine AS frontend
WORKDIR /ui
COPY primus-frontend/package*.json ./
RUN npm ci
COPY primus-frontend/ ./
RUN npm run build

FROM maven:3.9-eclipse-temurin-17 AS backend
WORKDIR /app
COPY demo/pom.xml .
COPY demo/src ./src
COPY --from=frontend /ui/dist/ ./src/main/resources/static/
RUN mvn -B -Dmaven.test.skip=true package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=backend /app/target/demo-0.0.1-SNAPSHOT.jar app.jar
ENV SPRING_PROFILES_ACTIVE=production
USER 10001
ENTRYPOINT ["java","-jar","app.jar"]
