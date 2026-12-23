FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B clean package
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/bookstore-0.1.0.jar app.jar
ENV BIND_ADDRESS=0.0.0.0
USER 10001
ENTRYPOINT ["java","-XX:MaxRAMPercentage=60","-jar","app.jar"]
