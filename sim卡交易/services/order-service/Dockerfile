FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /app
COPY pom.xml .
COPY services/common/pom.xml services/common/
COPY services/common/src services/common/src/
COPY services/order-service/pom.xml services/order-service/
COPY services/order-service/src services/order-service/src/
RUN mvn clean package -pl services/order-service -am -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/services/order-service/target/*.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]
