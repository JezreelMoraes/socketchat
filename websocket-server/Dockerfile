FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

COPY pom.xml .
COPY api-server/pom.xml api-server/
COPY websocket-server/pom.xml websocket-server/

COPY websocket-server/src websocket-server/src

RUN mvn package -DskipTests -q -pl websocket-server

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/websocket-server/target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]