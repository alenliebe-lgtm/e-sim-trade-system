FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /app
COPY pom.xml .
COPY services/common/pom.xml services/common/
COPY services/common/src services/common/src/
COPY services/user-service/pom.xml services/user-service/
COPY services/user-service/src services/user-service/src/
RUN mvn clean package -pl services/user-service -am -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/services/user-service/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
