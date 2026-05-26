FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

COPY pom.xml .
COPY api-server/pom.xml api-server/
COPY websocket-server/pom.xml websocket-server/

COPY api-server/src api-server/src

RUN mvn package -DskipTests -q -pl api-server

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/api-server/target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]