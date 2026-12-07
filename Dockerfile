FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
ENV SERVER_PORT=8080
ENV DEFAULT_STANDARD_BUFFER=1.15
ENV DEFAULT_SAFE_BUFFER=1.30
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]