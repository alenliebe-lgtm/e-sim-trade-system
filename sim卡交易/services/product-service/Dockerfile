FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /app
COPY pom.xml .
COPY services/common/pom.xml services/common/
COPY services/common/src services/common/src/
COPY services/product-service/pom.xml services/product-service/
COPY services/product-service/src services/product-service/src/
RUN mvn clean package -pl services/product-service -am -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/services/product-service/target/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
